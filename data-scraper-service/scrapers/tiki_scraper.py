"""
Tiki Product Scraper
Uses Tiki's public API endpoints for product data
"""
import httpx
import logging
import random
from typing import List
from schemas import ScrapedProduct, ScrapedReview
from scrapers.base_scraper import BaseScraper

logger = logging.getLogger(__name__)

# Tiki public API base URL
TIKI_API = "https://tiki.vn/api/v2"
TIKI_SEARCH = "https://tiki.vn/api/v2/products"


class TikiScraper(BaseScraper):
    """Scrape products from Tiki.vn using their public API"""

    def __init__(self):
        super().__init__()
        self.headers = {
            "User-Agent": "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36",
            "Accept": "application/json",
            "Accept-Language": "vi-VN,vi;q=0.9,en;q=0.8",
            "Referer": "https://tiki.vn",
        }

    async def scrape_products(self, keyword: str, max_products: int = 50) -> List[ScrapedProduct]:
        """Scrape products from Tiki search API"""
        products = []
        page = 1
        limit = min(max_products, 40)

        async with httpx.AsyncClient(timeout=30.0, follow_redirects=True) as client:
            while len(products) < max_products:
                try:
                    params = {
                        "q": keyword,
                        "page": page,
                        "limit": limit,
                        "sort": "top_seller",
                    }

                    response = await client.get(
                        TIKI_SEARCH,
                        params=params,
                        headers=self.headers,
                    )
                    response.raise_for_status()
                    data = response.json()

                    items = data.get("data", [])
                    if not items:
                        break

                    for item in items:
                        if len(products) >= max_products:
                            break
                        product = self._parse_tiki_product(item, keyword)
                        if product:
                            products.append(product)

                    page += 1
                    await self.delay(1.5, 3.0)

                except httpx.HTTPStatusError as e:
                    logger.warning(f"Tiki API error for '{keyword}' page {page}: {e.response.status_code}")
                    break
                except Exception as e:
                    logger.error(f"Tiki scraping error for '{keyword}': {e}")
                    break

        logger.info(f"Tiki: Scraped {len(products)} products for '{keyword}'")
        return products

    def _parse_tiki_product(self, item: dict, keyword: str) -> ScrapedProduct | None:
        """Parse a Tiki product item into ScrapedProduct"""
        try:
            product_id = str(item.get("id", ""))
            name = item.get("name", "")
            if not name or not product_id:
                return None

            price_vnd = item.get("price", 0)
            original_price_vnd = item.get("list_price") or item.get("original_price") or price_vnd

            # Get images
            images = []
            thumbnail = item.get("thumbnail_url", "")
            if thumbnail:
                images.append(thumbnail)

            # Get category from breadcrumbs
            categories = item.get("categories", {})
            category_name = categories.get("name", keyword) if isinstance(categories, dict) else keyword

            # Brand info
            brand_info = item.get("brand", {})
            brand_name = brand_info.get("name") if isinstance(brand_info, dict) else None

            # Seller info
            seller = item.get("current_seller", {})
            shop_name = seller.get("name", "") if isinstance(seller, dict) else ""

            return ScrapedProduct(
                source="tiki",
                source_id=product_id,
                name=name,
                slug=self.slugify(name) + f"-tiki-{product_id}",
                description=item.get("description", "") or item.get("short_description", ""),
                short_description=item.get("short_description", ""),
                price=self.vnd_to_usd(price_vnd),
                original_price=self.vnd_to_usd(original_price_vnd) if original_price_vnd > price_vnd else None,
                currency="USD",
                category_name=category_name,
                brand_name=brand_name,
                shop_name=shop_name,
                shop_location="Vietnam",
                images=images,
                rating=item.get("rating_average", 0),
                total_reviews=item.get("review_count", 0),
                total_sold=item.get("quantity_sold", {}).get("value", 0) if isinstance(item.get("quantity_sold"), dict) else 0,
                quantity=max(10, random.randint(50, 500)),
            )
        except Exception as e:
            logger.warning(f"Failed to parse Tiki product: {e}")
            return None

    async def scrape_reviews(self, source_product_id: str, max_reviews: int = 20) -> List[ScrapedReview]:
        """Scrape reviews from Tiki for a specific product"""
        reviews = []

        async with httpx.AsyncClient(timeout=30.0, follow_redirects=True) as client:
            try:
                params = {
                    "product_id": source_product_id,
                    "limit": min(max_reviews, 20),
                    "sort": "score|desc,id|desc,stars|all",
                    "page": 1,
                }
                response = await client.get(
                    f"{TIKI_API}/reviews",
                    params=params,
                    headers=self.headers,
                )
                response.raise_for_status()
                data = response.json()

                for item in data.get("data", []):
                    review = self._parse_tiki_review(item, source_product_id)
                    if review:
                        reviews.append(review)

            except Exception as e:
                logger.warning(f"Failed to scrape Tiki reviews for {source_product_id}: {e}")

        return reviews

    def _parse_tiki_review(self, item: dict, source_product_id: str) -> ScrapedReview | None:
        """Parse a Tiki review"""
        try:
            return ScrapedReview(
                source="tiki",
                source_product_id=source_product_id,
                rating=item.get("rating", 5),
                comment=item.get("content", ""),
                reviewer_name=item.get("created_by", {}).get("name", "Anonymous"),
                is_verified=item.get("customer_id") is not None,
                images=[img.get("full_path", "") for img in item.get("images", []) if img.get("full_path")],
            )
        except Exception as e:
            logger.warning(f"Failed to parse Tiki review: {e}")
            return None
