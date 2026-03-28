import { describe, it, expect, vi, beforeEach } from 'vitest';
import { EventBus, eventBus } from '@/lib/event-bus';

describe('EventBus (Observer Pattern)', () => {
  let bus: EventBus;

  beforeEach(() => {
    bus = new EventBus();
  });

  it('emits events to subscribed handlers', () => {
    const handler = vi.fn();
    bus.on('cart:updated', handler);
    bus.emit('cart:updated', { itemCount: 3 });
    expect(handler).toHaveBeenCalledWith({ itemCount: 3 });
  });

  it('supports multiple handlers for the same event', () => {
    const handler1 = vi.fn();
    const handler2 = vi.fn();
    bus.on('cart:updated', handler1);
    bus.on('cart:updated', handler2);
    bus.emit('cart:updated', { itemCount: 5 });
    expect(handler1).toHaveBeenCalledWith({ itemCount: 5 });
    expect(handler2).toHaveBeenCalledWith({ itemCount: 5 });
  });

  it('does not call handlers after unsubscribe', () => {
    const handler = vi.fn();
    const unsubscribe = bus.on('cart:updated', handler);
    unsubscribe();
    bus.emit('cart:updated', { itemCount: 1 });
    expect(handler).not.toHaveBeenCalled();
  });

  it('off removes a specific handler', () => {
    const handler1 = vi.fn();
    const handler2 = vi.fn();
    bus.on('notification:success', handler1);
    bus.on('notification:success', handler2);
    bus.off('notification:success', handler1);
    bus.emit('notification:success', { message: 'Done' });
    expect(handler1).not.toHaveBeenCalled();
    expect(handler2).toHaveBeenCalledWith({ message: 'Done' });
  });

  it('once fires handler only once', () => {
    const handler = vi.fn();
    bus.once('auth:login', handler);
    bus.emit('auth:login', { userId: 'u1', email: 'a@b.com' });
    bus.emit('auth:login', { userId: 'u2', email: 'c@d.com' });
    expect(handler).toHaveBeenCalledTimes(1);
    expect(handler).toHaveBeenCalledWith({ userId: 'u1', email: 'a@b.com' });
  });

  it('emits events without payload for void events', () => {
    const handler = vi.fn();
    bus.on('auth:logout', handler);
    bus.emit('auth:logout');
    expect(handler).toHaveBeenCalledTimes(1);
  });

  it('removeAllListeners clears handlers for a specific event', () => {
    const handler1 = vi.fn();
    const handler2 = vi.fn();
    bus.on('cart:updated', handler1);
    bus.on('notification:error', handler2);
    bus.removeAllListeners('cart:updated');
    bus.emit('cart:updated', { itemCount: 0 });
    bus.emit('notification:error', { message: 'Fail' });
    expect(handler1).not.toHaveBeenCalled();
    expect(handler2).toHaveBeenCalled();
  });

  it('removeAllListeners without args clears everything', () => {
    const handler1 = vi.fn();
    const handler2 = vi.fn();
    bus.on('cart:updated', handler1);
    bus.on('notification:info', handler2);
    bus.removeAllListeners();
    bus.emit('cart:updated', { itemCount: 0 });
    bus.emit('notification:info', { message: 'hi' });
    expect(handler1).not.toHaveBeenCalled();
    expect(handler2).not.toHaveBeenCalled();
  });

  it('listenerCount returns correct count', () => {
    expect(bus.listenerCount('cart:updated')).toBe(0);
    const unsub1 = bus.on('cart:updated', vi.fn());
    bus.on('cart:updated', vi.fn());
    expect(bus.listenerCount('cart:updated')).toBe(2);
    unsub1();
    expect(bus.listenerCount('cart:updated')).toBe(1);
  });

  it('handler errors do not break other handlers', () => {
    const errorSpy = vi.spyOn(console, 'error').mockImplementation(() => {});
    const badHandler = vi.fn(() => { throw new Error('oops'); });
    const goodHandler = vi.fn();
    bus.on('cart:updated', badHandler);
    bus.on('cart:updated', goodHandler);
    bus.emit('cart:updated', { itemCount: 1 });
    expect(goodHandler).toHaveBeenCalledWith({ itemCount: 1 });
    expect(errorSpy).toHaveBeenCalled();
    errorSpy.mockRestore();
  });

  it('emitting unsubscribed event does nothing', () => {
    // Should not throw
    bus.emit('order:created', { orderId: '1', orderNumber: 'ORD-001' });
  });

  it('singleton eventBus instance works', () => {
    const handler = vi.fn();
    const unsub = eventBus.on('product:viewed', handler);
    eventBus.emit('product:viewed', { productId: 'p1', productName: 'Test' });
    expect(handler).toHaveBeenCalledWith({ productId: 'p1', productName: 'Test' });
    unsub();
    eventBus.removeAllListeners();
  });
});
