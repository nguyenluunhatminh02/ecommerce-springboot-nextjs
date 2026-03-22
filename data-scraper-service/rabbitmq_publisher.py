"""
RabbitMQ Publisher for scraped data
"""
import json
import logging
import pika
from typing import List, Tuple
from config import settings
from schemas import ScrapedProduct, ScrapedReview

logger = logging.getLogger(__name__)


class RabbitMQPublisher:
    """Publish scraped data to RabbitMQ queues"""

    def __init__(self):
        self.connection = None
        self.channel = None

    def connect(self):
        """Establish connection to RabbitMQ"""
        try:
            credentials = pika.PlainCredentials(
                settings.rabbitmq_user,
                settings.rabbitmq_password,
            )
            params = pika.ConnectionParameters(
                host=settings.rabbitmq_host,
                port=settings.rabbitmq_port,
                virtual_host=settings.rabbitmq_vhost,
                credentials=credentials,
                heartbeat=600,
                blocked_connection_timeout=300,
            )
            self.connection = pika.BlockingConnection(params)
            self.channel = self.connection.channel()
            self._declare_infrastructure()
            logger.info("Connected to RabbitMQ at %s:%s", settings.rabbitmq_host, settings.rabbitmq_port)
        except Exception as e:
            logger.error("Failed to connect to RabbitMQ: %s", e)
            raise

    def _declare_infrastructure(self):
        """Declare exchange and queues"""
        # Declare exchange
        self.channel.exchange_declare(
            exchange=settings.exchange_scraper,
            exchange_type="topic",
            durable=True,
        )

        # Declare queues
        for queue_name in [
            settings.queue_scraped_products,
            settings.queue_scraped_reviews,
            settings.queue_scrape_jobs,
        ]:
            self.channel.queue_declare(queue=queue_name, durable=True)

        # Bind queues to exchange
        self.channel.queue_bind(
            queue=settings.queue_scraped_products,
            exchange=settings.exchange_scraper,
            routing_key="scraper.products",
        )
        self.channel.queue_bind(
            queue=settings.queue_scraped_reviews,
            exchange=settings.exchange_scraper,
            routing_key="scraper.reviews",
        )
        self.channel.queue_bind(
            queue=settings.queue_scrape_jobs,
            exchange=settings.exchange_scraper,
            routing_key="scraper.jobs",
        )

    def publish_product(self, product: ScrapedProduct):
        """Publish a single scraped product"""
        self._ensure_connected()
        body = product.model_dump_json()
        self.channel.basic_publish(
            exchange=settings.exchange_scraper,
            routing_key="scraper.products",
            body=body.encode("utf-8"),
            properties=pika.BasicProperties(
                delivery_mode=2,  # persistent
                content_type="application/json",
            ),
        )

    def publish_products(self, products: List[ScrapedProduct]) -> Tuple[int, List[str]]:
        """Publish a batch of scraped products"""
        self._ensure_connected()
        count = 0
        failed_product_ids: List[str] = []
        for product in products:
            try:
                self.publish_product(product)
                count += 1
            except Exception as e:
                logger.warning("Failed to publish product %s: %s", product.source_id, e)
                failed_product_ids.append(product.source_id)
        logger.info("Published %d/%d products to RabbitMQ", count, len(products))
        return count, failed_product_ids

    def publish_review(self, review: ScrapedReview):
        """Publish a single scraped review"""
        self._ensure_connected()
        body = review.model_dump_json()
        self.channel.basic_publish(
            exchange=settings.exchange_scraper,
            routing_key="scraper.reviews",
            body=body.encode("utf-8"),
            properties=pika.BasicProperties(
                delivery_mode=2,
                content_type="application/json",
            ),
        )

    def publish_reviews(self, reviews: List[ScrapedReview]) -> int:
        """Publish a batch of scraped reviews"""
        self._ensure_connected()
        count = 0
        for review in reviews:
            try:
                self.publish_review(review)
                count += 1
            except Exception as e:
                logger.warning("Failed to publish review: %s", e)
        logger.info("Published %d/%d reviews to RabbitMQ", count, len(reviews))
        return count

    def _ensure_connected(self):
        """Reconnect if connection is lost"""
        if self.connection is None or self.connection.is_closed:
            self.connect()

    def close(self):
        """Close connection"""
        if self.connection and not self.connection.is_closed:
            self.connection.close()
            logger.info("RabbitMQ connection closed")
