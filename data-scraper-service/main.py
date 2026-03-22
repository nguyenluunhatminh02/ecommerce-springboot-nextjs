"""
Data Scraper Service - FastAPI Application
Scrapes product data from Shopee/Tiki and publishes to RabbitMQ
for the Spring Boot backend to consume and seed the database.
"""
import asyncio
import uuid
import logging
from datetime import datetime
from contextlib import asynccontextmanager
from typing import Dict

from fastapi import FastAPI, HTTPException, BackgroundTasks
from fastapi.middleware.cors import CORSMiddleware

from config import settings
from schemas import ScrapeJobRequest, ScrapeJobStatus, ScrapedProduct
from scrapers.tiki_scraper import TikiScraper
from scrapers.shopee_scraper import ShopeeScraper
from rabbitmq_publisher import RabbitMQPublisher

# Logging
logging.basicConfig(
    level=logging.INFO,
    format="%(asctime)s [%(name)s] %(levelname)s: %(message)s",
)
logger = logging.getLogger("scraper-service")

# Global state
scrape_jobs: Dict[str, ScrapeJobStatus] = {}
publisher: RabbitMQPublisher = RabbitMQPublisher()
tiki_scraper = TikiScraper()
shopee_scraper = ShopeeScraper()


@asynccontextmanager
async def lifespan(app: FastAPI):
    """Startup and shutdown events"""
    # Startup
    try:
        publisher.connect()
        logger.info("RabbitMQ publisher connected")
    except Exception as e:
        logger.warning("RabbitMQ not available, will retry on demand: %s", e)
    yield
    # Shutdown
    publisher.close()


app = FastAPI(
    title=settings.app_name,
    version=settings.app_version,
    description="Scrapes product data from Shopee/Tiki and publishes to RabbitMQ",
    lifespan=lifespan,
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=settings.cors_origins,
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)


# ─── Keywords to scrape for each category ─────────────────────────────────
SCRAPE_KEYWORDS = {
    "shopee": [
        "điện thoại", "laptop", "thời trang nam", "thời trang nữ",
        "đồ gia dụng", "mỹ phẩm", "phụ kiện", "thể thao", "sách",
    ],
    "tiki": [
        "smartphone", "laptop", "fashion", "home appliance",
        "beauty", "headphones", "sports", "books",
    ],
}


async def run_scrape_job(job_id: str, source: str, keywords: list, max_products: int):
    """Background task to run scraping"""
    job = scrape_jobs[job_id]
    job.status = "running"
    job.started_at = datetime.utcnow()

    scraper = tiki_scraper if source == "tiki" else shopee_scraper
    per_keyword = max(1, max_products // len(keywords)) if keywords else max_products

    all_products = []

    for keyword in keywords:
        try:
            logger.info("Scraping %s: '%s' (max %d)", source, keyword, per_keyword)
            products = await scraper.scrape_products(keyword, per_keyword)
            all_products.extend(products)
            job.total_scraped = len(all_products)
        except Exception as e:
            error_msg = f"Error scraping '{keyword}' from {source}: {e}"
            logger.error(error_msg)
            job.errors.append(error_msg)

    # Publish to RabbitMQ
    try:
        published, failed_product_ids = publisher.publish_products(all_products)
        job.total_published = published
        if failed_product_ids:
            job.errors.append(
                f"Failed to publish {len(failed_product_ids)} products to RabbitMQ"
            )
    except Exception as e:
        error_msg = f"Failed to publish to RabbitMQ: {e}"
        logger.error(error_msg)
        job.errors.append(error_msg)

    job.status = "completed" if not job.errors else "completed_with_errors"
    job.completed_at = datetime.utcnow()
    logger.info(
        "Job %s completed: scraped=%d, published=%d, errors=%d",
        job_id, job.total_scraped, job.total_published, len(job.errors),
    )


# ─── API Endpoints ──────────────────────────────────────────────────────────


@app.get("/health")
async def health():
    """Health check"""
    return {
        "status": "healthy",
        "service": settings.app_name,
        "version": settings.app_version,
        "rabbitmq_connected": publisher.connection is not None and not publisher.connection.is_closed
        if publisher.connection else False,
    }


@app.post("/api/v1/scrape/start", response_model=ScrapeJobStatus)
async def start_scrape(request: ScrapeJobRequest, background_tasks: BackgroundTasks):
    """Start a new scraping job"""
    if request.source not in ("shopee", "tiki"):
        raise HTTPException(400, "Source must be 'shopee' or 'tiki'")

    job_id = str(uuid.uuid4())
    keywords = request.keywords or SCRAPE_KEYWORDS.get(request.source, [])

    job = ScrapeJobStatus(
        job_id=job_id,
        source=request.source,
        status="pending",
    )
    scrape_jobs[job_id] = job

    background_tasks.add_task(run_scrape_job, job_id, request.source, keywords, request.max_products)

    return job


@app.post("/api/v1/scrape/start-all", response_model=list[ScrapeJobStatus])
async def start_scrape_all(background_tasks: BackgroundTasks):
    """Start scraping from all sources with default keywords"""
    jobs = []
    for source in ["shopee", "tiki"]:
        job_id = str(uuid.uuid4())
        keywords = SCRAPE_KEYWORDS[source]

        job = ScrapeJobStatus(
            job_id=job_id,
            source=source,
            status="pending",
        )
        scrape_jobs[job_id] = job
        background_tasks.add_task(run_scrape_job, job_id, source, keywords, 100)
        jobs.append(job)

    return jobs


@app.get("/api/v1/scrape/status/{job_id}", response_model=ScrapeJobStatus)
async def get_job_status(job_id: str):
    """Get status of a scraping job"""
    if job_id not in scrape_jobs:
        raise HTTPException(404, "Job not found")
    return scrape_jobs[job_id]


@app.get("/api/v1/scrape/jobs", response_model=list[ScrapeJobStatus])
async def list_jobs():
    """List all scraping jobs"""
    return list(scrape_jobs.values())


@app.post("/api/v1/scrape/seed-direct")
async def seed_direct(background_tasks: BackgroundTasks):
    """
    Directly scrape and publish products from both sources
    without waiting for results. Returns immediately.
    """
    jobs = []
    for source in ["shopee", "tiki"]:
        job_id = str(uuid.uuid4())
        keywords = SCRAPE_KEYWORDS[source]
        job = ScrapeJobStatus(job_id=job_id, source=source, status="pending")
        scrape_jobs[job_id] = job
        background_tasks.add_task(run_scrape_job, job_id, source, keywords, 150)
        jobs.append(job)

    return {
        "message": "Scraping started for all sources",
        "jobs": [j.model_dump() for j in jobs],
    }


if __name__ == "__main__":
    import uvicorn
    uvicorn.run("main:app", host="0.0.0.0", port=8002, reload=True)
