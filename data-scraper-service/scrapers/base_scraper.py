"""
Base scraper with common utilities
"""
import asyncio
import random
import re
import logging
from abc import ABC, abstractmethod
from typing import List, Optional
from schemas import ScrapedProduct, ScrapedReview

logger = logging.getLogger(__name__)


class BaseScraper(ABC):
    """Base class for all scrapers"""

    def __init__(self):
        self.session = None

    @abstractmethod
    async def scrape_products(self, keyword: str, max_products: int = 50) -> List[ScrapedProduct]:
        """Scrape products by keyword"""
        pass

    @abstractmethod
    async def scrape_reviews(self, source_product_id: str, max_reviews: int = 20) -> List[ScrapedReview]:
        """Scrape reviews for a product"""
        pass

    @staticmethod
    def slugify(text: str) -> str:
        """Convert text to URL-friendly slug"""
        text = text.lower().strip()
        # Remove Vietnamese diacritics
        replacements = {
            'à': 'a', 'á': 'a', 'ả': 'a', 'ã': 'a', 'ạ': 'a',
            'ă': 'a', 'ằ': 'a', 'ắ': 'a', 'ẳ': 'a', 'ẵ': 'a', 'ặ': 'a',
            'â': 'a', 'ầ': 'a', 'ấ': 'a', 'ẩ': 'a', 'ẫ': 'a', 'ậ': 'a',
            'đ': 'd',
            'è': 'e', 'é': 'e', 'ẻ': 'e', 'ẽ': 'e', 'ẹ': 'e',
            'ê': 'e', 'ề': 'e', 'ế': 'e', 'ể': 'e', 'ễ': 'e', 'ệ': 'e',
            'ì': 'i', 'í': 'i', 'ỉ': 'i', 'ĩ': 'i', 'ị': 'i',
            'ò': 'o', 'ó': 'o', 'ỏ': 'o', 'õ': 'o', 'ọ': 'o',
            'ô': 'o', 'ồ': 'o', 'ố': 'o', 'ổ': 'o', 'ỗ': 'o', 'ộ': 'o',
            'ơ': 'o', 'ờ': 'o', 'ớ': 'o', 'ở': 'o', 'ỡ': 'o', 'ợ': 'o',
            'ù': 'u', 'ú': 'u', 'ủ': 'u', 'ũ': 'u', 'ụ': 'u',
            'ư': 'u', 'ừ': 'u', 'ứ': 'u', 'ử': 'u', 'ữ': 'u', 'ự': 'u',
            'ỳ': 'y', 'ý': 'y', 'ỷ': 'y', 'ỹ': 'y', 'ỵ': 'y',
        }
        for vn, en in replacements.items():
            text = text.replace(vn, en)
        text = re.sub(r'[^a-z0-9\s-]', '', text)
        text = re.sub(r'[\s-]+', '-', text)
        return text.strip('-')[:600]

    @staticmethod
    def vnd_to_usd(vnd_price: float) -> float:
        """Convert VND to USD (approximate)"""
        return round(vnd_price / 25000, 2)

    async def delay(self, min_s: float = 1.0, max_s: float = 3.0):
        """Random delay to respect rate limits"""
        await asyncio.sleep(random.uniform(min_s, max_s))
