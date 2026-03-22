"""
Configuration for Data Scraper Service
"""
from pydantic_settings import BaseSettings
from typing import List


class Settings(BaseSettings):
    # App
    app_name: str = "Data Scraper Service"
    app_version: str = "1.0.0"
    debug: bool = False

    # RabbitMQ
    rabbitmq_host: str = "localhost"
    rabbitmq_port: int = 5672
    rabbitmq_user: str = "guest"
    rabbitmq_password: str = "guest"
    rabbitmq_vhost: str = "/"

    # Queues
    queue_scraped_products: str = "scraper.products"
    queue_scraped_reviews: str = "scraper.reviews"
    queue_scrape_jobs: str = "scraper.jobs"
    exchange_scraper: str = "scraper.exchange"

    # Database (for direct seed fallback)
    database_url: str = "postgresql://postgres:postgres@localhost:5432/ecommerce_springboot"

    # Scraping
    scrape_delay_min: float = 1.0
    scrape_delay_max: float = 3.0
    max_products_per_category: int = 50
    max_retries: int = 3

    # CORS
    cors_origins: List[str] = ["http://localhost:3001", "http://localhost:8081"]

    class Config:
        env_file = ".env"
        case_sensitive = False


settings = Settings()
