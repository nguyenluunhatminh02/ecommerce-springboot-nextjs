package com.ecommerce.service;

import com.ecommerce.dto.request.CreateGiftCardRequest;
import com.ecommerce.dto.response.GiftCardResponse;
import com.ecommerce.dto.response.PageResponse;
import com.ecommerce.entity.GiftCard;
import com.ecommerce.entity.GiftCardTransaction;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.GiftCardRepository;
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
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class GiftCardService {

    private final GiftCardRepository giftCardRepository;

    public GiftCardResponse createGiftCard(CreateGiftCardRequest request, UUID purchasedByUserId) {
        log.info("Creating gift card with amount: {}", request.getInitialBalance());

        GiftCard giftCard = new GiftCard();
        giftCard.setCode(generateGiftCardCode());
        giftCard.setInitialBalance(request.getInitialBalance());
        giftCard.setCurrentBalance(request.getInitialBalance());
        giftCard.setCurrency(request.getCurrency() != null ? request.getCurrency() : "USD");
        giftCard.setRecipientName(request.getRecipientName());
        giftCard.setRecipientEmail(request.getRecipientEmail());
        giftCard.setSenderName(request.getSenderName());
        giftCard.setPersonalMessage(request.getPersonalMessage());
        giftCard.setTemplateDesign(request.getTemplateDesign());
        giftCard.setIsDigital(request.getIsDigital() != null ? request.getIsDigital() : true);
        giftCard.setStatus(GiftCard.GiftCardStatus.ACTIVE);
        giftCard.setType(GiftCard.GiftCardType.STANDARD);
        giftCard.setNotificationSent(false);

        if (request.getValidityDays() != null) {
            giftCard.setExpiresAt(LocalDateTime.now().plusDays(request.getValidityDays()));
        }

        // Create purchase transaction
        GiftCardTransaction purchaseTx = new GiftCardTransaction();
        purchaseTx.setGiftCard(giftCard);
        purchaseTx.setType(GiftCardTransaction.TransactionType.PURCHASE);
        purchaseTx.setAmount(request.getInitialBalance());
        purchaseTx.setBalanceBefore(BigDecimal.ZERO);
        purchaseTx.setBalanceAfter(request.getInitialBalance());
        purchaseTx.setDescription("Gift card purchased");

        giftCard.setTransactions(new ArrayList<>());
        giftCard.getTransactions().add(purchaseTx);

        giftCard = giftCardRepository.save(giftCard);
        log.info("Gift card created: {}", giftCard.getCode());
        return mapToResponse(giftCard);
    }

    public GiftCardResponse redeemGiftCard(String code, UUID userId) {
        log.info("Redeeming gift card: {} for user: {}", code, userId);

        GiftCard giftCard = giftCardRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));

        validateGiftCard(giftCard);

        if (giftCard.getRecipient() != null) {
            throw new BadRequestException("Gift card has already been redeemed");
        }

        giftCard.setActivatedAt(LocalDateTime.now());

        giftCardRepository.save(giftCard);
        log.info("Gift card redeemed successfully");
        return mapToResponse(giftCard);
    }

    public BigDecimal useGiftCard(String code, BigDecimal amount, UUID orderId) {
        log.info("Using gift card: {} amount: {} for order: {}", code, amount, orderId);

        GiftCard giftCard = giftCardRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));

        validateGiftCard(giftCard);

        if (giftCard.getCurrentBalance().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Gift card has no balance");
        }

        BigDecimal amountToUse = amount.min(giftCard.getCurrentBalance());
        BigDecimal balanceBefore = giftCard.getCurrentBalance();
        giftCard.setCurrentBalance(giftCard.getCurrentBalance().subtract(amountToUse));

        if (giftCard.getCurrentBalance().compareTo(BigDecimal.ZERO) == 0) {
            giftCard.setStatus(GiftCard.GiftCardStatus.DEPLETED);
        }

        giftCard.setLastUsedAt(LocalDateTime.now());

        // Record transaction
        GiftCardTransaction tx = new GiftCardTransaction();
        tx.setGiftCard(giftCard);
        tx.setType(GiftCardTransaction.TransactionType.REDEEM);
        tx.setAmount(amountToUse.negate());
        tx.setBalanceBefore(balanceBefore);
        tx.setBalanceAfter(giftCard.getCurrentBalance());
        tx.setReferenceType("ORDER");
        tx.setReferenceId(orderId);
        tx.setDescription("Used for order #" + orderId);

        if (giftCard.getTransactions() == null) {
            giftCard.setTransactions(new ArrayList<>());
        }
        giftCard.getTransactions().add(tx);

        giftCardRepository.save(giftCard);
        log.info("Gift card used: {} amount: {}", code, amountToUse);
        return amountToUse;
    }

    public void refundToGiftCard(String code, BigDecimal amount, UUID orderId) {
        log.info("Refunding to gift card: {} amount: {}", code, amount);

        GiftCard giftCard = giftCardRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));

        BigDecimal balanceBefore = giftCard.getCurrentBalance();
        giftCard.setCurrentBalance(giftCard.getCurrentBalance().add(amount));
        giftCard.setStatus(GiftCard.GiftCardStatus.ACTIVE);

        GiftCardTransaction tx = new GiftCardTransaction();
        tx.setGiftCard(giftCard);
        tx.setType(GiftCardTransaction.TransactionType.REFUND);
        tx.setAmount(amount);
        tx.setBalanceBefore(balanceBefore);
        tx.setBalanceAfter(giftCard.getCurrentBalance());
        tx.setReferenceType("REFUND");
        tx.setReferenceId(orderId);
        tx.setDescription("Refund from order #" + orderId);

        if (giftCard.getTransactions() == null) {
            giftCard.setTransactions(new ArrayList<>());
        }
        giftCard.getTransactions().add(tx);

        giftCardRepository.save(giftCard);
        log.info("Gift card refunded successfully");
    }

    @Transactional(readOnly = true)
    public GiftCardResponse getGiftCard(Long id) {
        GiftCard giftCard = giftCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));
        return mapToResponse(giftCard);
    }

    @Transactional(readOnly = true)
    public GiftCardResponse getGiftCardByCode(String code) {
        GiftCard giftCard = giftCardRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));
        return mapToResponse(giftCard);
    }

    @Transactional(readOnly = true)
    public BigDecimal checkBalance(String code) {
        GiftCard giftCard = giftCardRepository.findByCode(code)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));
        return giftCard.getCurrentBalance();
    }

    @Transactional(readOnly = true)
    public PageResponse<GiftCardResponse> getAllGiftCards(int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<GiftCard> giftCards = giftCardRepository.findAll(pageable);

        List<GiftCardResponse> content = giftCards.getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());

        PageResponse<GiftCardResponse> response = new PageResponse<>();
        response.setContent(content);
        response.setPage(giftCards.getNumber());
        response.setSize(giftCards.getSize());
        response.setTotalElements(giftCards.getTotalElements());
        response.setTotalPages(giftCards.getTotalPages());
        response.setLast(giftCards.isLast());
        return response;
    }

    @Transactional(readOnly = true)
    public List<GiftCardResponse> getUserGiftCards(UUID userId) {
        return giftCardRepository.findByPurchasedById(userId, PageRequest.of(0, 100))
                .getContent().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public void deactivateGiftCard(Long id) {
        GiftCard giftCard = giftCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));
        giftCard.setStatus(GiftCard.GiftCardStatus.SUSPENDED);
        giftCardRepository.save(giftCard);
        log.info("Gift card deactivated: {}", id);
    }

    public void activateGiftCard(Long id) {
        GiftCard giftCard = giftCardRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Gift card not found"));
        giftCard.setStatus(GiftCard.GiftCardStatus.ACTIVE);
        giftCardRepository.save(giftCard);
        log.info("Gift card activated: {}", id);
    }

    public List<GiftCardResponse> batchCreateGiftCards(BigDecimal amount, int quantity, Integer validityDays) {
        log.info("Batch creating {} gift cards with amount: {}", quantity, amount);
        List<GiftCardResponse> results = new ArrayList<>();

        for (int i = 0; i < quantity; i++) {
            GiftCard giftCard = new GiftCard();
            giftCard.setCode(generateGiftCardCode());
            giftCard.setInitialBalance(amount);
            giftCard.setCurrentBalance(amount);
            giftCard.setCurrency("USD");
            giftCard.setStatus(GiftCard.GiftCardStatus.ACTIVE);
            giftCard.setType(GiftCard.GiftCardType.STANDARD);
            giftCard.setIsDigital(true);
            giftCard.setNotificationSent(false);

            if (validityDays != null) {
                giftCard.setExpiresAt(LocalDateTime.now().plusDays(validityDays));
            }

            giftCard = giftCardRepository.save(giftCard);
            results.add(mapToResponse(giftCard));
        }

        log.info("{} gift cards created successfully", quantity);
        return results;
    }

    private void validateGiftCard(GiftCard giftCard) {
        if (giftCard.getStatus() == GiftCard.GiftCardStatus.SUSPENDED ||
                giftCard.getStatus() == GiftCard.GiftCardStatus.CANCELLED) {
            throw new BadRequestException("Gift card is " + giftCard.getStatus().name().toLowerCase());
        }
        if (giftCard.getStatus() == GiftCard.GiftCardStatus.EXPIRED) {
            throw new BadRequestException("Gift card has expired");
        }
        if (giftCard.getExpiresAt() != null && giftCard.getExpiresAt().isBefore(LocalDateTime.now())) {
            giftCard.setStatus(GiftCard.GiftCardStatus.EXPIRED);
            giftCardRepository.save(giftCard);
            throw new BadRequestException("Gift card has expired");
        }
    }

    private String generateGiftCardCode() {
        String code;
        do {
            code = "GC-" + UUID.randomUUID().toString().substring(0, 12).toUpperCase().replace("-", "");
        } while (giftCardRepository.existsByCode(code));
        return code;
    }

    private GiftCardResponse mapToResponse(GiftCard giftCard) {
        List<GiftCardResponse.GiftCardTransactionResponse> txResponses = new ArrayList<>();
        if (giftCard.getTransactions() != null) {
            txResponses = giftCard.getTransactions().stream()
                    .map(tx -> GiftCardResponse.GiftCardTransactionResponse.builder()
                            .id(tx.getId())
                            .transactionType(tx.getType() != null ? tx.getType().name() : null)
                            .amount(tx.getAmount())
                            .balanceAfter(tx.getBalanceAfter())
                            .orderId(tx.getReferenceId())
                            .description(tx.getDescription())
                            .createdAt(tx.getCreatedAt())
                            .build())
                    .collect(Collectors.toList());
        }

        return GiftCardResponse.builder()
                .id(giftCard.getId())
                .code(giftCard.getCode())
                .initialBalance(giftCard.getInitialBalance())
                .currentBalance(giftCard.getCurrentBalance())
                .currency(giftCard.getCurrency())
                .status(giftCard.getStatus() != null ? giftCard.getStatus().name() : null)
                .isActive(giftCard.getStatus() == GiftCard.GiftCardStatus.ACTIVE)
                .expiresAt(giftCard.getExpiresAt())
                .recipientName(giftCard.getRecipientName())
                .recipientEmail(giftCard.getRecipientEmail())
                .senderName(giftCard.getSenderName())
                .personalMessage(giftCard.getPersonalMessage())
                .templateDesign(giftCard.getTemplateDesign())
                .transactions(txResponses)
                .createdAt(giftCard.getCreatedAt())
                .updatedAt(giftCard.getUpdatedAt())
                .build();
    }
}
