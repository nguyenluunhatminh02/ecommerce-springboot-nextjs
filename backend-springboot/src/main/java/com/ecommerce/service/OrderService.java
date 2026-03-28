package com.ecommerce.service;

import com.ecommerce.config.KafkaConfig;
import com.ecommerce.dto.request.CreateOrderRequest;
import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.*;
import com.ecommerce.enums.OrderStatus;
import com.ecommerce.enums.PaymentStatus;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.mapper.OrderMapper;
import com.ecommerce.repository.*;
import com.ecommerce.service.chain.OrderValidationPipeline;
import com.ecommerce.service.decorator.AuditLogDecorator;
import com.ecommerce.service.factory.OutboxEventFactory;
import com.ecommerce.service.saga.OrderSagaOrchestrator;
import com.ecommerce.service.statemachine.OrderStateMachine;
import com.ecommerce.service.statemachine.OrderStateActions;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final CartRepository cartRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final CouponRepository couponRepository;
    private final OrderMapper orderMapper;
    private final ApplicationEventPublisher eventPublisher;
    private final UserRepository userRepository;
    private final OrderSagaOrchestrator orderSagaOrchestrator;
    private final OutboxService outboxService;
    private final OrderStateMachine orderStateMachine;
    private final OrderStateActions orderStateActions;
    private final OrderValidationPipeline orderValidationPipeline;
    private final AuditLogDecorator auditLogDecorator;
    private final OutboxEventFactory outboxEventFactory;

    @Transactional
    public OrderResponse createOrder(UUID userId, CreateOrderRequest request) {
        Address shippingAddress = addressRepository.findByIdAndUserId(request.getShippingAddressId(), userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getShippingAddressId()));

        Address billingAddress = shippingAddress;
        if (request.getBillingAddressId() != null) {
            billingAddress = addressRepository.findByIdAndUserId(request.getBillingAddressId(), userId)
                    .orElseThrow(() -> new ResourceNotFoundException("Address", "id", request.getBillingAddressId()));
        }

        // Get cart items
        Cart cart = cartRepository.findByUserIdWithItems(userId)
                .orElseThrow(() -> new BadRequestException("Cart is empty"));

        if (cart.getItems().isEmpty()) {
            throw new BadRequestException("Cart is empty");
        }

        // Group items by shop
        Map<UUID, List<CartItem>> itemsByShop = new LinkedHashMap<>();
        for (CartItem item : cart.getItems()) {
            UUID shopId = item.getProduct().getShop().getId();
            itemsByShop.computeIfAbsent(shopId, k -> new ArrayList<>()).add(item);
        }

        List<Order> orders = new ArrayList<>();
        for (Map.Entry<UUID, List<CartItem>> entry : itemsByShop.entrySet()) {
            List<CartItem> shopItems = entry.getValue();
            Shop shop = shopItems.get(0).getProduct().getShop();

            Order order = buildOrder(userId, shop, shippingAddress, billingAddress, request);

            BigDecimal subtotal = BigDecimal.ZERO;
            for (CartItem cartItem : shopItems) {
                BigDecimal price = cartItem.getPrice();
                OrderItem orderItem = OrderItem.builder()
                        .product(cartItem.getProduct())
                        .variant(cartItem.getVariant())
                        .productName(cartItem.getProduct().getName())
                        .productSku(cartItem.getProduct().getSku() != null ? cartItem.getProduct().getSku() : "N/A")
                        .productImage(getProductImage(cartItem.getProduct()))
                        .variantName(cartItem.getVariant() != null ? cartItem.getVariant().getName() : null)
                        .price(price)
                        .quantity(cartItem.getQuantity())
                        .subtotal(price.multiply(BigDecimal.valueOf(cartItem.getQuantity())))
                        .build();
                order.addItem(orderItem);
                subtotal = subtotal.add(orderItem.getSubtotal());
            }

            order.setSubtotal(subtotal);
            order.setTotalAmount(subtotal.add(order.getShippingFee()).add(order.getTaxAmount()).subtract(order.getDiscountAmount()));

            // Apply coupon
            if (request.getCouponCode() != null) {
                applyCoupon(order, request.getCouponCode());
            }

            // Record initial status
            OrderStatusHistory history = OrderStatusHistory.builder()
                    .fromStatus(null)
                    .toStatus(OrderStatus.PENDING)
                    .note("Order created")
                    .changedBy("SYSTEM")
                    .build();
            order.addStatusHistory(history);

            orders.add(orderRepository.save(order));
        }

        // Clear cart
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setTotalItems(0);
        cartRepository.save(cart);

        for (Order savedOrder : orders) {
            // Fix Bug 3: Execute validation pipeline BEFORE saga starts
            orderValidationPipeline.validate(savedOrder);

            // Execute Order Saga for each order (reserves inventory, processes payment, confirms)
            orderSagaOrchestrator.startSaga(savedOrder);

            // Fix Bug 2: Publish outbox event and audit log for ALL orders, not just the first one
            Map<String, Object> eventData = outboxEventFactory.createOrderCreatedEvent(savedOrder);
            outboxService.saveEvent("Order", savedOrder.getId().toString(),
                    "ORDER_CREATED", KafkaConfig.TOPIC_ORDER_CREATED, eventData);

            // Decorator: Audit log the order creation
            auditLogDecorator.logOrderAction(savedOrder.getId().toString(), "CREATE",
                    "Order " + savedOrder.getOrderNumber() + " created");
        }

        Order mainOrder = orders.get(0);

        log.info("Created {} order(s) for user {} with saga orchestration", orders.size(), userId);
        return orderMapper.toResponse(mainOrder);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderById(UUID orderId, UUID userId) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public OrderResponse getOrderByOrderNumber(String orderNumber, UUID userId) {
        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "orderNumber", orderNumber));
        if (!order.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Order", "orderNumber", orderNumber);
        }
        return orderMapper.toResponse(order);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getUserOrders(UUID userId, OrderStatus status, String keyword, Pageable pageable) {
        Page<Order> page = orderRepository.searchUserOrders(userId, status, normalizeKeyword(keyword), pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getUserOrdersByStatus(UUID userId, OrderStatus status, Pageable pageable) {
        Page<Order> page = orderRepository.findByUserIdAndStatusAndIsDeletedFalseOrderByCreatedAtDesc(userId, status, pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getShopOrders(UUID shopId, OrderStatus status, String keyword, Pageable pageable) {
        Page<Order> page = orderRepository.searchShopOrders(shopId, status, normalizeKeyword(keyword), pageable);
        return toPageResponse(page);
    }

    @Transactional(readOnly = true)
    public PageResponse<OrderResponse> getAllOrders(OrderStatus status, String keyword, Pageable pageable) {
        Page<Order> page = orderRepository.searchAllOrders(status, normalizeKeyword(keyword), pageable);
        return toPageResponse(page);
    }

    @Transactional
    public OrderResponse updateOrderStatus(UUID orderId, OrderStatus newStatus, String note) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        OrderStatus oldStatus = order.getStatus();

        // State Machine: Validate the transition is allowed
        orderStateMachine.validateTransition(oldStatus, newStatus);

        order.setStatus(newStatus);

        // State Machine: Apply state entry actions
        Map<String, Object> actions = orderStateActions.getStateEntryActions(newStatus);
        if (actions.containsKey("confirmedAt")) order.setConfirmedAt((LocalDateTime) actions.get("confirmedAt"));
        if (actions.containsKey("shippedAt")) order.setShippedAt((LocalDateTime) actions.get("shippedAt"));
        if (actions.containsKey("deliveredAt")) {
            order.setDeliveredAt((LocalDateTime) actions.get("deliveredAt"));
        }
        if (actions.containsKey("markPaymentCompleted")) {
            order.setPaymentStatus(PaymentStatus.COMPLETED);
            order.setPaidAt(LocalDateTime.now());
        }
        if (actions.containsKey("cancelledAt")) order.setCancelledAt((LocalDateTime) actions.get("cancelledAt"));
        if (actions.containsKey("refundedAt")) {
            order.setRefundedAt((LocalDateTime) actions.get("refundedAt"));
        }
        if (actions.containsKey("markPaymentRefunded")) {
            order.setPaymentStatus(PaymentStatus.REFUNDED);
        }

        OrderStatusHistory history = OrderStatusHistory.builder()
                .fromStatus(oldStatus)
                .toStatus(newStatus)
                .note(note)
                .changedBy("ADMIN")
                .build();
        order.addStatusHistory(history);

        order = orderRepository.save(order);
        log.info("Order {} status changed from {} to {}", order.getOrderNumber(), oldStatus, newStatus);

        // Factory: Create outbox event
        Map<String, Object> eventData = outboxEventFactory.createOrderStatusChangedEvent(order, oldStatus, newStatus, note);
        outboxService.saveEvent("Order", order.getId().toString(),
                "ORDER_STATUS_CHANGED", KafkaConfig.TOPIC_ORDER_STATUS_CHANGED, eventData);

        // Decorator: Audit log
        auditLogDecorator.logOrderAction(order.getId().toString(), "STATUS_CHANGE",
                oldStatus + " → " + newStatus + (note != null ? ": " + note : ""));

        return orderMapper.toResponse(order);
    }

    @Transactional
    public OrderResponse cancelOrder(UUID orderId, UUID userId, String reason) {
        Order order = orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        // State Machine: Verify cancellation is allowed from current state
        if (!orderStateMachine.isCancellable(order.getStatus())) {
            throw new BadRequestException("Cannot cancel order with status: " + order.getStatus());
        }

        OrderStatus oldStatus = order.getStatus();
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelReason(reason);
        order.setCancelledAt(LocalDateTime.now());

        OrderStatusHistory history = OrderStatusHistory.builder()
                .fromStatus(oldStatus)
                .toStatus(OrderStatus.CANCELLED)
                .note("Cancelled by customer: " + (reason != null ? reason : ""))
                .changedBy("CUSTOMER")
                .build();
        order.addStatusHistory(history);

        order = orderRepository.save(order);
        log.info("Order {} cancelled by user {}", order.getOrderNumber(), userId);

        // Factory: Create cancellation event
        Map<String, Object> cancelEvent = outboxEventFactory.createOrderCancelledEvent(order, reason, userId.toString());
        outboxService.saveEvent("Order", order.getId().toString(),
                "ORDER_CANCELLED", KafkaConfig.TOPIC_ORDER_STATUS_CHANGED, cancelEvent);

        // Decorator: Audit log
        auditLogDecorator.logOrderAction(order.getId().toString(), "CANCEL",
                "Cancelled by customer: " + (reason != null ? reason : "no reason"));

        return orderMapper.toResponse(order);
    }

    private String normalizeKeyword(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return keyword.trim();
    }

    // ==================== Helper Methods ====================

    private Order buildOrder(UUID userId, Shop shop, Address shippingAddr, Address billingAddr, CreateOrderRequest request) {
        User user = userRepository.getReferenceById(userId);

        return Order.builder()
                .orderNumber(generateOrderNumber())
                .user(user)
                .shop(shop)
                .status(OrderStatus.PENDING)
                .paymentStatus(PaymentStatus.PENDING)
                .paymentMethod(request.getPaymentMethod())
                .subtotal(BigDecimal.ZERO)
                .shippingFee(BigDecimal.ZERO)
                .taxAmount(BigDecimal.ZERO)
                .discountAmount(BigDecimal.ZERO)
                .totalAmount(BigDecimal.ZERO)
                .currency("USD")
                .customerNote(request.getNote())
                // Shipping address
                .shippingName(shippingAddr.getFullName())
                .shippingPhone(shippingAddr.getPhone())
                .shippingAddressLine1(shippingAddr.getAddressLine1())
                .shippingAddressLine2(shippingAddr.getAddressLine2())
                .shippingCity(shippingAddr.getCity())
                .shippingState(shippingAddr.getProvince())
                .shippingCountry(shippingAddr.getCountry())
                .shippingPostalCode(shippingAddr.getPostalCode())
                // Billing address
                .billingName(billingAddr.getFullName())
                .billingPhone(billingAddr.getPhone())
                .billingAddressLine1(billingAddr.getAddressLine1())
                .billingAddressLine2(billingAddr.getAddressLine2())
                .billingCity(billingAddr.getCity())
                .billingState(billingAddr.getProvince())
                .billingCountry(billingAddr.getCountry())
                .billingPostalCode(billingAddr.getPostalCode())
                .build();
    }

    private void applyCoupon(Order order, String couponCode) {
        couponRepository.findByCodeAndIsActiveTrue(couponCode).ifPresent(coupon -> {
            if (!coupon.isValid()) return;
            
            // Fix Bug 1: Only apply coupon if it belongs to the same shop, or is a system coupon (shop == null)
            if (coupon.getShop() != null && !coupon.getShop().getId().equals(order.getShop().getId())) return;
            
            if (coupon.getMinOrderAmount() != null && order.getSubtotal().compareTo(coupon.getMinOrderAmount()) < 0) return;

            BigDecimal discount;
            if (coupon.getDiscountType().name().equals("PERCENTAGE")) {
                discount = order.getSubtotal().multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
                if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                    discount = coupon.getMaxDiscountAmount();
                }
            } else {
                discount = coupon.getDiscountValue();
            }

            order.setDiscountAmount(discount);
            order.setCouponCode(couponCode);
            order.setTotalAmount(order.getSubtotal().add(order.getShippingFee()).add(order.getTaxAmount()).subtract(discount));
            coupon.setUsedCount(coupon.getUsedCount() + 1);
        });
    }

    private String generateOrderNumber() {
        return "ORD-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }

    private String getProductImage(Product product) {
        if (product.getImages() == null || product.getImages().isEmpty()) return null;
        return product.getImages().stream()
                .filter(ProductImage::getIsPrimary)
                .findFirst()
                .map(ProductImage::getUrl)
                .orElse(product.getImages().iterator().next().getUrl());
    }

    private PageResponse<OrderResponse> toPageResponse(Page<Order> page) {
        return PageResponse.<OrderResponse>builder()
                .content(page.getContent().stream().map(orderMapper::toResponse).toList())
                .page(page.getNumber())
                .size(page.getSize())
                .totalElements(page.getTotalElements())
                .totalPages(page.getTotalPages())
                .first(page.isFirst())
                .last(page.isLast())
                .hasNext(page.hasNext())
                .hasPrevious(page.hasPrevious())
                .build();
    }
}
