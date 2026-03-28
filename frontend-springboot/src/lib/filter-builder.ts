// Builder Pattern - Fluent API for constructing complex product filter queries
// Provides a chainable interface that's more readable than raw object construction

import { ProductFilterParams } from '@/types';

export class ProductFilterBuilder {
  private params: Partial<ProductFilterParams> = {};

  keyword(keyword: string): this {
    this.params.keyword = keyword || undefined;
    return this;
  }

  category(categoryId: string): this {
    this.params.categoryId = categoryId || undefined;
    return this;
  }

  brand(brandId: string): this {
    this.params.brandId = brandId || undefined;
    return this;
  }

  priceRange(min?: number, max?: number): this {
    if (min !== undefined && min >= 0) this.params.minPrice = min;
    if (max !== undefined && max > 0) this.params.maxPrice = max;
    return this;
  }

  minRating(rating: number): this {
    if (rating >= 0 && rating <= 5) {
      this.params.minRating = rating;
    }
    return this;
  }

  sortBy(field: string, direction: 'asc' | 'desc' = 'desc'): this {
    this.params.sortBy = field;
    this.params.sortDirection = direction;
    return this;
  }

  page(page: number): this {
    this.params.page = Math.max(0, page);
    return this;
  }

  size(size: number): this {
    this.params.size = Math.max(1, Math.min(100, size));
    return this;
  }

  featured(): this {
    this.params.sortBy = 'featured';
    this.params.sortDirection = 'desc';
    return this;
  }

  newest(): this {
    this.params.sortBy = 'createdAt';
    this.params.sortDirection = 'desc';
    return this;
  }

  cheapest(): this {
    this.params.sortBy = 'price';
    this.params.sortDirection = 'asc';
    return this;
  }

  mostExpensive(): this {
    this.params.sortBy = 'price';
    this.params.sortDirection = 'desc';
    return this;
  }

  bestRated(): this {
    this.params.sortBy = 'averageRating';
    this.params.sortDirection = 'desc';
    return this;
  }

  bestSelling(): this {
    this.params.sortBy = 'soldCount';
    this.params.sortDirection = 'desc';
    return this;
  }

  reset(): this {
    this.params = {};
    return this;
  }

  build(): ProductFilterParams {
    return {
      keyword: this.params.keyword,
      categoryId: this.params.categoryId,
      brandId: this.params.brandId,
      minPrice: this.params.minPrice,
      maxPrice: this.params.maxPrice,
      minRating: this.params.minRating,
      sortBy: this.params.sortBy || 'createdAt',
      sortDirection: this.params.sortDirection || 'desc',
      page: this.params.page ?? 0,
      size: this.params.size ?? 24,
    };
  }
}

// Convenience factory
export function filterProducts(): ProductFilterBuilder {
  return new ProductFilterBuilder();
}
