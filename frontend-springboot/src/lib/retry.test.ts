import { describe, it, expect, vi, beforeEach } from 'vitest';
import { withRetry, CircuitBreaker, CircuitBreakerError } from '@/lib/retry';

describe('withRetry (Retry Pattern)', () => {
  beforeEach(() => {
    vi.useFakeTimers();
  });

  it('returns result on first success', async () => {
    const fn = vi.fn().mockResolvedValue('ok');
    const result = await withRetry(fn);
    expect(result).toBe('ok');
    expect(fn).toHaveBeenCalledTimes(1);
  });

  it('retries on retryable error and succeeds', async () => {
    const fn = vi.fn()
      .mockRejectedValueOnce({ response: { status: 503 } })
      .mockResolvedValue('recovered');

    vi.useRealTimers(); // Need real timers for delay
    const result = await withRetry(fn, { maxRetries: 2, baseDelay: 10, maxDelay: 50, jitter: false });
    expect(result).toBe('recovered');
    expect(fn).toHaveBeenCalledTimes(2);
  });

  it('throws after all retries exhausted', async () => {
    const error = { response: { status: 500 } };
    const fn = vi.fn().mockRejectedValue(error);

    vi.useRealTimers();
    await expect(
      withRetry(fn, { maxRetries: 2, baseDelay: 10, maxDelay: 50, jitter: false })
    ).rejects.toEqual(error);
    expect(fn).toHaveBeenCalledTimes(3); // 1 initial + 2 retries
  });

  it('does not retry non-retryable errors (e.g. 400)', async () => {
    const error = { response: { status: 400 } };
    const fn = vi.fn().mockRejectedValue(error);

    vi.useRealTimers();
    await expect(withRetry(fn, { maxRetries: 3, baseDelay: 10 })).rejects.toEqual(error);
    expect(fn).toHaveBeenCalledTimes(1);
  });

  it('does not retry 401 errors', async () => {
    const error = { response: { status: 401 } };
    const fn = vi.fn().mockRejectedValue(error);

    vi.useRealTimers();
    await expect(withRetry(fn, { maxRetries: 3, baseDelay: 10 })).rejects.toEqual(error);
    expect(fn).toHaveBeenCalledTimes(1);
  });

  it('retries network errors (no response)', async () => {
    const error = { code: 'ERR_NETWORK' };
    const fn = vi.fn()
      .mockRejectedValueOnce(error)
      .mockResolvedValue('ok');

    vi.useRealTimers();
    const result = await withRetry(fn, { maxRetries: 2, baseDelay: 10, jitter: false });
    expect(result).toBe('ok');
    expect(fn).toHaveBeenCalledTimes(2);
  });

  it('retries timeout errors', async () => {
    const error = { code: 'ECONNABORTED', response: undefined };
    const fn = vi.fn()
      .mockRejectedValueOnce(error)
      .mockResolvedValue('ok');

    vi.useRealTimers();
    const result = await withRetry(fn, { maxRetries: 2, baseDelay: 10, jitter: false });
    expect(result).toBe('ok');
  });

  it('calls onRetry callback with attempt info', async () => {
    const onRetry = vi.fn();
    const error = { response: { status: 503 } };
    const fn = vi.fn()
      .mockRejectedValueOnce(error)
      .mockResolvedValue('ok');

    vi.useRealTimers();
    await withRetry(fn, { maxRetries: 2, baseDelay: 10, maxDelay: 50, jitter: false, onRetry });
    expect(onRetry).toHaveBeenCalledTimes(1);
    expect(onRetry).toHaveBeenCalledWith(1, error, expect.any(Number));
  });

  it('retries 429 rate limit errors', async () => {
    const fn = vi.fn()
      .mockRejectedValueOnce({ response: { status: 429 } })
      .mockResolvedValue('ok');

    vi.useRealTimers();
    const result = await withRetry(fn, { maxRetries: 2, baseDelay: 10, jitter: false });
    expect(result).toBe('ok');
  });
});

describe('CircuitBreaker', () => {
  it('starts in CLOSED state', () => {
    const cb = new CircuitBreaker();
    expect(cb.getState()).toBe('CLOSED');
  });

  it('allows requests in CLOSED state', async () => {
    const cb = new CircuitBreaker();
    const result = await cb.execute(() => Promise.resolve('ok'));
    expect(result).toBe('ok');
  });

  it('opens after reaching failure threshold', async () => {
    const cb = new CircuitBreaker({ failureThreshold: 3, resetTimeout: 60000 });

    for (let i = 0; i < 3; i++) {
      try {
        await cb.execute(() => Promise.reject(new Error('fail')));
      } catch {}
    }

    expect(cb.getState()).toBe('OPEN');
  });

  it('rejects requests when OPEN', async () => {
    const cb = new CircuitBreaker({ failureThreshold: 2, resetTimeout: 60000 });

    // Trip the breaker
    for (let i = 0; i < 2; i++) {
      try {
        await cb.execute(() => Promise.reject(new Error('fail')));
      } catch {}
    }

    await expect(cb.execute(() => Promise.resolve('ok'))).rejects.toThrow(CircuitBreakerError);
  });

  it('transitions to HALF_OPEN after resetTimeout', async () => {
    vi.useFakeTimers();
    const cb = new CircuitBreaker({ failureThreshold: 2, resetTimeout: 5000 });

    for (let i = 0; i < 2; i++) {
      try {
        await cb.execute(() => Promise.reject(new Error('fail')));
      } catch {}
    }
    expect(cb.getState()).toBe('OPEN');

    vi.advanceTimersByTime(5001);
    expect(cb.getState()).toBe('HALF_OPEN');
    vi.useRealTimers();
  });

  it('closes again on success in HALF_OPEN state', async () => {
    vi.useFakeTimers();
    const cb = new CircuitBreaker({ failureThreshold: 2, resetTimeout: 1000, halfOpenMaxAttempts: 1 });

    for (let i = 0; i < 2; i++) {
      try {
        await cb.execute(() => Promise.reject(new Error('fail')));
      } catch {}
    }

    vi.advanceTimersByTime(1001);
    expect(cb.getState()).toBe('HALF_OPEN');

    const result = await cb.execute(() => Promise.resolve('recovered'));
    expect(result).toBe('recovered');
    expect(cb.getState()).toBe('CLOSED');
    vi.useRealTimers();
  });

  it('reopens on failure in HALF_OPEN state', async () => {
    vi.useFakeTimers();
    const cb = new CircuitBreaker({ failureThreshold: 2, resetTimeout: 1000, halfOpenMaxAttempts: 1 });

    for (let i = 0; i < 2; i++) {
      try {
        await cb.execute(() => Promise.reject(new Error('fail')));
      } catch {}
    }

    vi.advanceTimersByTime(1001);
    try {
      await cb.execute(() => Promise.reject(new Error('still failing')));
    } catch {}

    expect(cb.getState()).toBe('OPEN');
    vi.useRealTimers();
  });

  it('reset returns to CLOSED state', async () => {
    const cb = new CircuitBreaker({ failureThreshold: 1 });
    try {
      await cb.execute(() => Promise.reject(new Error('fail')));
    } catch {}

    expect(cb.getState()).toBe('OPEN');
    cb.reset();
    expect(cb.getState()).toBe('CLOSED');
  });
});
