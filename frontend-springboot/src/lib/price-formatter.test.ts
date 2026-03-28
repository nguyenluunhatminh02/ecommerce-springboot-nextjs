import { describe, it, expect } from 'vitest';
import {
  VNDPriceFormatter,
  USDPriceFormatter,
  CompactPriceFormatter,
  PriceFormatterContext,
  createPriceFormatter,
} from '@/lib/price-formatter';

describe('VNDPriceFormatter (Strategy Pattern)', () => {
  const formatter = new VNDPriceFormatter();

  it('formats VND currency', () => {
    const result = formatter.format(1500000);
    // The result should contain "1.500.000" and VND symbol
    expect(result).toContain('1.500.000');
  });

  it('formats zero amount', () => {
    const result = formatter.format(0);
    expect(result).toContain('0');
  });

  it('formatRange shows single price when min equals max', () => {
    const result = formatter.formatRange(500000, 500000);
    expect(result).toContain('500.000');
    expect(result).not.toContain('-');
  });

  it('formatRange shows range when min differs from max', () => {
    const result = formatter.formatRange(100000, 500000);
    expect(result).toContain('100.000');
    expect(result).toContain('500.000');
    expect(result).toContain('-');
  });

  it('formatWithDiscount calculates correct percentage', () => {
    const result = formatter.formatWithDiscount(80000, 100000);
    expect(result.discount).toBe('-20%');
    expect(result.formatted).toContain('80.000');
  });

  it('formatWithDiscount returns empty discount when no saving', () => {
    const result = formatter.formatWithDiscount(100000, 100000);
    expect(result.discount).toBe('');
  });
});

describe('USDPriceFormatter (Strategy Pattern)', () => {
  const formatter = new USDPriceFormatter();

  it('formats USD currency with 2 decimal places', () => {
    const result = formatter.format(49.99);
    expect(result).toBe('$49.99');
  });

  it('format rounds to 2 decimals', () => {
    const result = formatter.format(1234.5);
    expect(result).toBe('$1,234.50');
  });

  it('formatRange with different values uses em dash', () => {
    const result = formatter.formatRange(10, 50);
    expect(result).toContain('$10.00');
    expect(result).toContain('$50.00');
  });

  it('formatWithDiscount calculates discount', () => {
    const result = formatter.formatWithDiscount(75, 100);
    expect(result.discount).toBe('-25%');
    expect(result.formatted).toBe('$75.00');
  });
});

describe('CompactPriceFormatter (Strategy Pattern)', () => {
  const formatter = new CompactPriceFormatter('₫');

  it('formats millions as M', () => {
    expect(formatter.format(1500000)).toBe('1.5M₫');
  });

  it('formats thousands as K', () => {
    expect(formatter.format(50000)).toBe('50.0K₫');
  });

  it('formats billions as B', () => {
    expect(formatter.format(2500000000)).toBe('2.5B₫');
  });

  it('formats small amounts as-is', () => {
    expect(formatter.format(999)).toBe('999₫');
  });

  it('supports custom suffix', () => {
    const dollarFormatter = new CompactPriceFormatter('$');
    expect(dollarFormatter.format(5000)).toBe('5.0K$');
  });
});

describe('PriceFormatterContext', () => {
  it('defaults to VND formatter', () => {
    const context = new PriceFormatterContext();
    const result = context.format(1000000);
    expect(result).toContain('1.000.000');
  });

  it('switches strategy at runtime', () => {
    const context = new PriceFormatterContext();
    context.setStrategy(new USDPriceFormatter());
    expect(context.format(99.99)).toBe('$99.99');

    context.setStrategy(new CompactPriceFormatter());
    expect(context.format(5000000)).toBe('5.0M₫');
  });

  it('delegates formatRange to current strategy', () => {
    const context = new PriceFormatterContext(new USDPriceFormatter());
    const result = context.formatRange(10, 20);
    expect(result).toContain('$10.00');
    expect(result).toContain('$20.00');
  });

  it('delegates formatWithDiscount to current strategy', () => {
    const context = new PriceFormatterContext(new VNDPriceFormatter());
    const result = context.formatWithDiscount(90000, 100000);
    expect(result.discount).toBe('-10%');
  });
});

describe('createPriceFormatter factory', () => {
  it('creates VND formatter for vi locale', () => {
    const formatter = createPriceFormatter('vi');
    expect(formatter).toBeInstanceOf(VNDPriceFormatter);
  });

  it('creates USD formatter for en locale', () => {
    const formatter = createPriceFormatter('en');
    expect(formatter).toBeInstanceOf(USDPriceFormatter);
  });

  it('creates Compact formatter for compact locale', () => {
    const formatter = createPriceFormatter('compact');
    expect(formatter).toBeInstanceOf(CompactPriceFormatter);
  });
});
