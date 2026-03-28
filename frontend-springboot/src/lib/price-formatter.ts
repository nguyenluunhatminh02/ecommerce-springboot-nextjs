// Strategy Pattern - Price formatting strategies for different locales and display contexts
// Allows switching between different formatting algorithms at runtime

export interface PriceFormatStrategy {
  format(amount: number): string;
  formatRange(min: number, max: number): string;
  formatWithDiscount(price: number, originalPrice: number): { formatted: string; discount: string };
}

// Vietnamese Dong formatting
export class VNDPriceFormatter implements PriceFormatStrategy {
  format(amount: number): string {
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(amount);
  }

  formatRange(min: number, max: number): string {
    if (min === max) return this.format(min);
    return `${this.format(min)} - ${this.format(max)}`;
  }

  formatWithDiscount(price: number, originalPrice: number): { formatted: string; discount: string } {
    const discountPercent = originalPrice > price
      ? Math.round(((originalPrice - price) / originalPrice) * 100)
      : 0;
    return {
      formatted: this.format(price),
      discount: discountPercent > 0 ? `-${discountPercent}%` : '',
    };
  }
}

// USD formatting
export class USDPriceFormatter implements PriceFormatStrategy {
  format(amount: number): string {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 2,
      maximumFractionDigits: 2,
    }).format(amount);
  }

  formatRange(min: number, max: number): string {
    if (min === max) return this.format(min);
    return `${this.format(min)} – ${this.format(max)}`;
  }

  formatWithDiscount(price: number, originalPrice: number): { formatted: string; discount: string } {
    const discountPercent = originalPrice > price
      ? Math.round(((originalPrice - price) / originalPrice) * 100)
      : 0;
    return {
      formatted: this.format(price),
      discount: discountPercent > 0 ? `-${discountPercent}%` : '',
    };
  }
}

// Compact formatting (e.g., 1.2M, 500K) for dashboards/analytics
export class CompactPriceFormatter implements PriceFormatStrategy {
  private suffix: string;

  constructor(suffix: string = '₫') {
    this.suffix = suffix;
  }

  format(amount: number): string {
    if (amount >= 1_000_000_000) {
      return `${(amount / 1_000_000_000).toFixed(1)}B${this.suffix}`;
    }
    if (amount >= 1_000_000) {
      return `${(amount / 1_000_000).toFixed(1)}M${this.suffix}`;
    }
    if (amount >= 1_000) {
      return `${(amount / 1_000).toFixed(1)}K${this.suffix}`;
    }
    return `${amount}${this.suffix}`;
  }

  formatRange(min: number, max: number): string {
    if (min === max) return this.format(min);
    return `${this.format(min)} - ${this.format(max)}`;
  }

  formatWithDiscount(price: number, originalPrice: number): { formatted: string; discount: string } {
    const discountPercent = originalPrice > price
      ? Math.round(((originalPrice - price) / originalPrice) * 100)
      : 0;
    return {
      formatted: this.format(price),
      discount: discountPercent > 0 ? `-${discountPercent}%` : '',
    };
  }
}

// Strategy context - holds the current formatter and allows switching
export class PriceFormatterContext {
  private strategy: PriceFormatStrategy;

  constructor(strategy?: PriceFormatStrategy) {
    this.strategy = strategy ?? new VNDPriceFormatter();
  }

  setStrategy(strategy: PriceFormatStrategy): void {
    this.strategy = strategy;
  }

  getStrategy(): PriceFormatStrategy {
    return this.strategy;
  }

  format(amount: number): string {
    return this.strategy.format(amount);
  }

  formatRange(min: number, max: number): string {
    return this.strategy.formatRange(min, max);
  }

  formatWithDiscount(price: number, originalPrice: number) {
    return this.strategy.formatWithDiscount(price, originalPrice);
  }
}

// Factory for creating formatters by locale
export function createPriceFormatter(locale: 'vi' | 'en' | 'compact'): PriceFormatStrategy {
  switch (locale) {
    case 'vi':
      return new VNDPriceFormatter();
    case 'en':
      return new USDPriceFormatter();
    case 'compact':
      return new CompactPriceFormatter();
    default:
      return new VNDPriceFormatter();
  }
}
