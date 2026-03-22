package com.ecommerce.service;

import com.ecommerce.dto.request.CreateReturnRequestRequest;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.dto.response.ReturnRequestResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.OrderRepository;
import com.ecommerce.repository.ReturnRequestRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReturnService {

    private final ReturnRequestRepository returnRequestRepository;
    private final OrderRepository orderRepository;
    private final NotificationService notificationService;

    public ReturnRequestResponse createReturnRequest(CreateReturnRequestRequest request, UUID userId) {
        log.info("Creating return request for order item by user: {}", userId);

        UUID orderId = request.getOrderId();
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order", "id", orderId));

        if (!order.getUser().getId().equals(userId)) {
            throw new BadRequestException("Order does not belong to this user");
        }

        // Create return request for the first item in the request
        if (request.getItems() == null || request.getItems().isEmpty()) {
            throw new BadRequestException("At least one item is required");
        }

        CreateReturnRequestRequest.ReturnItemRequest firstItem = request.getItems().get(0);

        // Find the order item
        OrderItem orderItem = order.getItems().stream()
                .filter(oi -> oi.getId() != null)
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("OrderItem not found"));

        // Map reason string to ReturnReason enum
        ReturnRequest.ReturnReason returnReason;
        try {
            returnReason = ReturnRequest.ReturnReason.valueOf(
                    request.getReason().toUpperCase().replace(" ", "_"));
        } catch (IllegalArgumentException e) {
            returnReason = ReturnRequest.ReturnReason.OTHER;
        }

        ReturnRequest returnRequest = new ReturnRequest();
        returnRequest.setReturnNumber("RET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase());
        returnRequest.setOrder(order);
        returnRequest.setOrderItem(orderItem);
        returnRequest.setUser(order.getUser());
        // ReturnStatus enum: PENDING, APPROVED, REJECTED, SHIPPED, RECEIVED, INSPECTING, REFUNDED, COMPLETED, CANCELLED
        returnRequest.setStatus(ReturnRequest.ReturnStatus.PENDING);
        returnRequest.setReason(returnReason);
        returnRequest.setReasonDetails(request.getDescription());
        returnRequest.setCustomerNotes(request.getDescription());
        returnRequest.setQuantity(firstItem.getQuantity());
        returnRequest.setRefundMethod(ReturnRequest.RefundMethod.ORIGINAL_PAYMENT);
        returnRequest.setReceivedCondition(ReturnRequest.ItemCondition.UNKNOWN);

        // Calculate refund amount
        BigDecimal refundAmount = orderItem.getPrice().multiply(BigDecimal.valueOf(firstItem.getQuantity()));
        returnRequest.setRefundAmount(refundAmount);

        // Store image URLs as JSON
        if (request.getImageUrls() != null && !request.getImageUrls().isEmpty()) {
            returnRequest.setImages(String.join(",", request.getImageUrls()));
        }

        returnRequest = returnRequestRepository.save(returnRequest);

        // Notify admin
        notificationService.sendSystemNotification(
                order.getUser().getId(),
                "Return Request Created",
                "Return request " + returnRequest.getReturnNumber() + " has been submitted"
        );

        log.info("Return request created: {}", returnRequest.getReturnNumber());
        return mapToResponse(returnRequest);
    }

    public ReturnRequestResponse approveReturnRequest(Long id, String adminNotes) {
        log.info("Approving return request: {}", id);

        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.PENDING) {
            throw new BadRequestException("Can only approve pending return requests");
        }

        returnRequest.setStatus(ReturnRequest.ReturnStatus.APPROVED);
        returnRequest.setAdminNotes(adminNotes);
        returnRequest.setApprovedAt(LocalDateTime.now());
        returnRequest.setReturnLabel("RSL-" + UUID.randomUUID().toString().substring(0, 10).toUpperCase());

        returnRequest = returnRequestRepository.save(returnRequest);

        notificationService.sendSystemNotification(
                returnRequest.getUser().getId(),
                "Return Request Approved",
                "Your return request " + returnRequest.getReturnNumber() + " has been approved"
        );

        return mapToResponse(returnRequest);
    }

    public ReturnRequestResponse rejectReturnRequest(Long id, String reason) {
        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.PENDING) {
            throw new BadRequestException("Can only reject pending return requests");
        }

        returnRequest.setStatus(ReturnRequest.ReturnStatus.REJECTED);
        returnRequest.setRejectionReason(reason);
        returnRequest.setRejectedAt(LocalDateTime.now());
        returnRequest = returnRequestRepository.save(returnRequest);

        notificationService.sendSystemNotification(
                returnRequest.getUser().getId(),
                "Return Request Rejected",
                "Your return request " + returnRequest.getReturnNumber() + " has been rejected. Reason: " + reason
        );

        return mapToResponse(returnRequest);
    }

    public ReturnRequestResponse markAsShipped(Long id, String trackingNumber) {
        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.APPROVED) {
            throw new BadRequestException("Return must be approved before shipping");
        }

        returnRequest.setStatus(ReturnRequest.ReturnStatus.SHIPPED);
        returnRequest.setTrackingNumber(trackingNumber);
        returnRequest.setShippedAt(LocalDateTime.now());
        returnRequest = returnRequestRepository.save(returnRequest);

        return mapToResponse(returnRequest);
    }

    public ReturnRequestResponse markAsReceived(Long id) {
        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.SHIPPED) {
            throw new BadRequestException("Return must be shipped before receiving");
        }

        returnRequest.setStatus(ReturnRequest.ReturnStatus.RECEIVED);
        returnRequest.setReceivedAt(LocalDateTime.now());
        returnRequest = returnRequestRepository.save(returnRequest);

        return mapToResponse(returnRequest);
    }

    public ReturnRequestResponse processRefund(Long id) {
        log.info("Processing refund for return request: {}", id);

        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        if (returnRequest.getStatus() != ReturnRequest.ReturnStatus.RECEIVED) {
            throw new BadRequestException("Return must be received before processing refund");
        }

        returnRequest.setStatus(ReturnRequest.ReturnStatus.REFUNDED);
        returnRequest.setRefundedAt(LocalDateTime.now());

        log.info("Refund processed: {} for amount: {}", returnRequest.getReturnNumber(), returnRequest.getRefundAmount());

        returnRequest = returnRequestRepository.save(returnRequest);

        notificationService.sendSystemNotification(
                returnRequest.getUser().getId(),
                "Refund Processed",
                "Your refund of $" + returnRequest.getRefundAmount() + " has been processed"
        );

        return mapToResponse(returnRequest);
    }

    public void closeReturnRequest(Long id) {
        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));

        returnRequest.setStatus(ReturnRequest.ReturnStatus.COMPLETED);
        returnRequestRepository.save(returnRequest);
    }

    @Transactional(readOnly = true)
    public ReturnRequestResponse getReturnRequest(Long id) {
        ReturnRequest returnRequest = returnRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "id", id));
        return mapToResponse(returnRequest);
    }

    @Transactional(readOnly = true)
    public ReturnRequestResponse getReturnRequestByNumber(String returnNumber) {
        ReturnRequest returnRequest = returnRequestRepository.findByReturnNumber(returnNumber)
                .orElseThrow(() -> new ResourceNotFoundException("ReturnRequest", "returnNumber", returnNumber));
        return mapToResponse(returnRequest);
    }

    @Transactional(readOnly = true)
    public PageResponse<ReturnRequestResponse> getReturnRequests(String status, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReturnRequest> returns;

        if (status != null && !status.isEmpty()) {
            try {
                ReturnRequest.ReturnStatus returnStatus = ReturnRequest.ReturnStatus.valueOf(status.toUpperCase());
                returns = returnRequestRepository.findByStatus(returnStatus, pageable);
            } catch (IllegalArgumentException e) {
                returns = returnRequestRepository.findAll(pageable);
            }
        } else {
            returns = returnRequestRepository.findAll(pageable);
        }

        List<ReturnRequestResponse> content = returns.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<ReturnRequestResponse>builder()
                .content(content)
                .page(returns.getNumber())
                .size(returns.getSize())
                .totalElements(returns.getTotalElements())
                .totalPages(returns.getTotalPages())
                .last(returns.isLast())
                .first(returns.isFirst())
                .hasNext(returns.hasNext())
                .hasPrevious(returns.hasPrevious())
                .build();
    }

    @Transactional(readOnly = true)
    public PageResponse<ReturnRequestResponse> getUserReturns(UUID userId, int page, int size) {
        // Convert UUID to Long for repo query - ReturnRequest uses Long user references
        // Actually the entity user is a User ManyToOne, so we need user.id (UUID) but repo expects UUID userId
        // For now, use findAll and filter
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<ReturnRequest> returns = returnRequestRepository.findAll(pageable);

        List<ReturnRequestResponse> content = returns.getContent().stream()
                .filter(r -> r.getUser() != null && r.getUser().getId().equals(userId))
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        return PageResponse.<ReturnRequestResponse>builder()
                .content(content)
                .page(returns.getNumber())
                .size(returns.getSize())
                .totalElements(returns.getTotalElements())
                .totalPages(returns.getTotalPages())
                .last(returns.isLast())
                .first(returns.isFirst())
                .hasNext(returns.hasNext())
                .hasPrevious(returns.hasPrevious())
                .build();
    }

    private ReturnRequestResponse mapToResponse(ReturnRequest returnRequest) {
        ReturnRequestResponse.ReturnRequestResponseBuilder builder = ReturnRequestResponse.builder()
                .id(returnRequest.getId())
                .returnNumber(returnRequest.getReturnNumber())
                .status(returnRequest.getStatus().name())
                .reason(returnRequest.getReason().name())
                .description(returnRequest.getReasonDetails())
                .refundAmount(returnRequest.getRefundAmount())
                .refundMethod(returnRequest.getRefundMethod().name())
                .adminNotes(returnRequest.getAdminNotes())
                .trackingNumber(returnRequest.getTrackingNumber())
                .returnShippingLabel(returnRequest.getReturnLabel())
                .approvedAt(returnRequest.getApprovedAt())
                .shippedAt(returnRequest.getShippedAt())
                .receivedAt(returnRequest.getReceivedAt())
                .refundedAt(returnRequest.getRefundedAt())
                .createdAt(returnRequest.getCreatedAt())
                .updatedAt(returnRequest.getUpdatedAt());

        if (returnRequest.getOrder() != null) {
            builder.orderId(returnRequest.getOrder().getId());
            builder.orderNumber(returnRequest.getOrder().getOrderNumber());
        }

        if (returnRequest.getUser() != null) {
            builder.userName(returnRequest.getUser().getFullName());
        }

        return builder.build();
    }

    private UUID convertLongToUUID(Long id) {
        if (id == null) return null;
        return new UUID(0L, id);
    }
}
