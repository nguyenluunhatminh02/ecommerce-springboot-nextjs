package com.ecommerce.mapper;

import com.ecommerce.dto.response.OrderResponse;
import com.ecommerce.entity.*;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class OrderMapper {

    public OrderResponse toResponse(Order order) {
        if (order == null) return null;

        return OrderResponse.builder()
                .id(order.getId())
                .orderNumber(order.getOrderNumber())
                .status(order.getStatus() != null ? order.getStatus().name() : null)
                .paymentStatus(order.getPaymentStatus() != null ? order.getPaymentStatus().name() : null)
                .paymentMethod(order.getPaymentMethod() != null ? order.getPaymentMethod().name() : null)
                .subtotal(order.getSubtotal())
                .shippingFee(order.getShippingFee())
                .taxAmount(order.getTaxAmount())
                .discountAmount(order.getDiscountAmount())
                .totalAmount(order.getTotalAmount())
                .currency(order.getCurrency())
                .couponCode(order.getCouponCode())
                .note(order.getCustomerNote())
                .shippingAddress(mapShippingAddress(order))
                .items(mapItems(order.getItems()))
                .confirmedAt(order.getConfirmedAt())
                .shippedAt(order.getShippedAt())
                .deliveredAt(order.getDeliveredAt())
                .cancelledAt(order.getCancelledAt())
                .cancelReason(order.getCancelReason())
                .createdAt(order.getCreatedAt())
                .build();
    }

    public List<OrderResponse> toResponseList(List<Order> orders) {
        if (orders == null) return Collections.emptyList();
        return orders.stream().map(this::toResponse).collect(Collectors.toList());
    }

    private OrderResponse.ShippingAddressResponse mapShippingAddress(Order order) {
        return OrderResponse.ShippingAddressResponse.builder()
                .fullName(order.getShippingName())
                .phone(order.getShippingPhone())
                .addressLine1(order.getShippingAddressLine1())
                .addressLine2(order.getShippingAddressLine2())
                .city(order.getShippingCity())
                .province(order.getShippingState())
                .country(order.getShippingCountry())
                .postalCode(order.getShippingPostalCode())
                .build();
    }

    private List<OrderResponse.OrderItemResponse> mapItems(List<OrderItem> items) {
        if (items == null) return Collections.emptyList();
        return items.stream()
                .map(item -> OrderResponse.OrderItemResponse.builder()
                        .id(item.getId())
                        .productId(item.getProduct() != null ? item.getProduct().getId() : null)
                        .productName(item.getProductName())
                        .productSlug(item.getProduct() != null ? item.getProduct().getSlug() : null)
                        .productSku(item.getProductSku())
                        .productImage(item.getProductImage())
                        .variantName(item.getVariantName())
                        .price(item.getPrice())
                        .quantity(item.getQuantity())
                        .subtotal(item.getSubtotal())
                        .isReviewed(item.getIsReviewed())
                        .build())
                .collect(Collectors.toList());
    }
}
