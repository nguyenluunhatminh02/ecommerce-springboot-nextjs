"""
Data schemas for scraped products
"""
from pydantic import BaseModel, Field
from typing import Optional, List
from datetime import datetime
import uuid


class ScrapedProduct(BaseModel):
    """Product data scraped from external sources"""
    source: str = Field(..., description="Source platform: shopee, tiki")
    source_id: str = Field(..., description="Product ID on the source platform")
    name: str = Field(..., max_length=500)
    slug: str = Field(..., max_length=600)
    description: Optional[str] = None
    short_description: Optional[str] = None
    price: float = Field(..., gt=0)
    original_price: Optional[float] = None
    currency: str = "VND"
    category_name: str = ""
    category_path: Optional[str] = None
    brand_name: Optional[str] = None
    shop_name: Optional[str] = None
    shop_location: Optional[str] = None
    images: List[str] = Field(default_factory=list)
    rating: Optional[float] = None
    total_reviews: int = 0
    total_sold: int = 0
    quantity: int = 100
    specifications: Optional[dict] = None
    scraped_at: datetime = Field(default_factory=datetime.utcnow)


class ScrapedReview(BaseModel):
    """Review data scraped from external sources"""
    source: str
    source_product_id: str
    rating: int = Field(..., ge=1, le=5)
    comment: Optional[str] = None
    reviewer_name: Optional[str] = None
    review_date: Optional[datetime] = None
    images: List[str] = Field(default_factory=list)
    is_verified: bool = False


class ScrapeJobRequest(BaseModel):
    """Request to start a scraping job"""
    source: str = Field(..., description="shopee or tiki")
    keywords: List[str] = Field(default_factory=list)
    categories: List[str] = Field(default_factory=list)
    max_products: int = Field(default=100, ge=1, le=500)


class ScrapeJobStatus(BaseModel):
    """Status of a scraping job"""
    job_id: str
    source: str
    status: str  # pending, running, completed, failed
    total_scraped: int = 0
    total_published: int = 0
    errors: List[str] = Field(default_factory=list)
    started_at: Optional[datetime] = None
    completed_at: Optional[datetime] = None
