import { describe, it, expect } from 'vitest';
import { ProductFilterBuilder, filterProducts } from '@/lib/filter-builder';

describe('ProductFilterBuilder (Builder Pattern)', () => {
  it('builds default params when no methods chained', () => {
    const params = new ProductFilterBuilder().build();
    expect(params).toEqual({
      keyword: undefined,
      categoryId: undefined,
      brandId: undefined,
      minPrice: undefined,
      maxPrice: undefined,
      minRating: undefined,
      sortBy: 'createdAt',
      sortDirection: 'desc',
      page: 0,
      size: 24,
    });
  });

  it('chains all filter methods fluently', () => {
    const params = filterProducts()
      .keyword('laptop')
      .category('cat-1')
      .brand('brand-1')
      .priceRange(1000000, 5000000)
      .minRating(4)
      .sortBy('price', 'asc')
      .page(2)
      .size(12)
      .build();

    expect(params).toEqual({
      keyword: 'laptop',
      categoryId: 'cat-1',
      brandId: 'brand-1',
      minPrice: 1000000,
      maxPrice: 5000000,
      minRating: 4,
      sortBy: 'price',
      sortDirection: 'asc',
      page: 2,
      size: 12,
    });
  });

  it('preset newest() sets correct sort', () => {
    const params = filterProducts().newest().build();
    expect(params.sortBy).toBe('createdAt');
    expect(params.sortDirection).toBe('desc');
  });

  it('preset cheapest() sets price asc', () => {
    const params = filterProducts().cheapest().build();
    expect(params.sortBy).toBe('price');
    expect(params.sortDirection).toBe('asc');
  });

  it('preset mostExpensive() sets price desc', () => {
    const params = filterProducts().mostExpensive().build();
    expect(params.sortBy).toBe('price');
    expect(params.sortDirection).toBe('desc');
  });

  it('preset bestRated() sets averageRating desc', () => {
    const params = filterProducts().bestRated().build();
    expect(params.sortBy).toBe('averageRating');
    expect(params.sortDirection).toBe('desc');
  });

  it('preset bestSelling() sets soldCount desc', () => {
    const params = filterProducts().bestSelling().build();
    expect(params.sortBy).toBe('soldCount');
    expect(params.sortDirection).toBe('desc');
  });

  it('clamps page to minimum 0', () => {
    const params = filterProducts().page(-5).build();
    expect(params.page).toBe(0);
  });

  it('clamps size between 1 and 100', () => {
    expect(filterProducts().size(0).build().size).toBe(1);
    expect(filterProducts().size(200).build().size).toBe(100);
    expect(filterProducts().size(50).build().size).toBe(50);
  });

  it('ignores invalid minRating', () => {
    expect(filterProducts().minRating(6).build().minRating).toBeUndefined();
    expect(filterProducts().minRating(-1).build().minRating).toBeUndefined();
  });

  it('accepts valid minRating 0', () => {
    expect(filterProducts().minRating(0).build().minRating).toBe(0);
  });

  it('reset clears all params', () => {
    const builder = filterProducts()
      .keyword('phone')
      .category('cat-1')
      .priceRange(100, 500);

    const resetParams = builder.reset().build();
    expect(resetParams.keyword).toBeUndefined();
    expect(resetParams.categoryId).toBeUndefined();
    expect(resetParams.minPrice).toBeUndefined();
  });

  it('empty keyword is treated as undefined', () => {
    const params = filterProducts().keyword('').build();
    expect(params.keyword).toBeUndefined();
  });

  it('filterProducts convenience factory works', () => {
    const params = filterProducts().keyword('test').build();
    expect(params.keyword).toBe('test');
  });
});
