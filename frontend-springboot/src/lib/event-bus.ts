// Observer Pattern - Typed EventBus for cross-component communication
// Enables decoupled pub/sub messaging between components (e.g., cart updates, notifications, auth events)

type EventHandler<T = unknown> = (payload: T) => void;

export interface EventMap {
  'cart:updated': { itemCount: number };
  'cart:item-added': { productId: string; productName: string; quantity: number };
  'cart:item-removed': { productId: string };
  'auth:login': { userId: string; email: string };
  'auth:logout': undefined;
  'auth:session-expired': undefined;
  'notification:success': { message: string; duration?: number };
  'notification:error': { message: string; duration?: number };
  'notification:info': { message: string; duration?: number };
  'product:viewed': { productId: string; productName: string };
  'order:created': { orderId: string; orderNumber: string };
  'order:status-changed': { orderId: string; status: string };
}

export type EventName = keyof EventMap;

class EventBus {
  private handlers: Map<string, Set<EventHandler<any>>> = new Map();

  on<E extends EventName>(event: E, handler: EventHandler<EventMap[E]>): () => void {
    if (!this.handlers.has(event)) {
      this.handlers.set(event, new Set());
    }
    this.handlers.get(event)!.add(handler);

    // Return unsubscribe function
    return () => this.off(event, handler);
  }

  off<E extends EventName>(event: E, handler: EventHandler<EventMap[E]>): void {
    const eventHandlers = this.handlers.get(event);
    if (eventHandlers) {
      eventHandlers.delete(handler);
      if (eventHandlers.size === 0) {
        this.handlers.delete(event);
      }
    }
  }

  emit<E extends EventName>(event: E, ...args: EventMap[E] extends undefined ? [] : [EventMap[E]]): void {
    const eventHandlers = this.handlers.get(event);
    if (eventHandlers) {
      const payload = args[0];
      eventHandlers.forEach((handler) => {
        try {
          handler(payload);
        } catch (error) {
          console.error(`EventBus: Error in handler for "${event}":`, error);
        }
      });
    }
  }

  once<E extends EventName>(event: E, handler: EventHandler<EventMap[E]>): () => void {
    const wrappedHandler: EventHandler<EventMap[E]> = (payload) => {
      this.off(event, wrappedHandler);
      handler(payload);
    };
    return this.on(event, wrappedHandler);
  }

  removeAllListeners(event?: EventName): void {
    if (event) {
      this.handlers.delete(event);
    } else {
      this.handlers.clear();
    }
  }

  listenerCount(event: EventName): number {
    return this.handlers.get(event)?.size ?? 0;
  }
}

export const eventBus = new EventBus();
export { EventBus };
