package com.ecommerce.service;

import com.ecommerce.dto.request.WalletOperationRequest;
import com.ecommerce.dto.response.WalletResponse;
import com.ecommerce.entity.User;
import com.ecommerce.entity.UserWallet;
import com.ecommerce.entity.WalletTransaction;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.UserRepository;
import com.ecommerce.repository.UserWalletRepository;
import com.ecommerce.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class WalletService {

    private final UserWalletRepository walletRepository;
    private final WalletTransactionRepository transactionRepository;
    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID userId) {
        UserWallet wallet = getOrCreateWallet(userId);
        return mapToResponse(wallet);
    }

    @Transactional
    public WalletResponse deposit(UUID userId, WalletOperationRequest request) {
        UserWallet wallet = getOrCreateWallet(userId);

        BigDecimal amount = request.getAmount();
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Deposit amount must be positive");
        }

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.deposit(amount);

        WalletTransaction txn = WalletTransaction.builder()
                .transactionNumber(generateTxnNumber())
                .wallet(wallet)
                .type(WalletTransaction.TransactionType.DEPOSIT)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(wallet.getBalance())
                .currency(wallet.getCurrency())
                .status(WalletTransaction.TransactionStatus.COMPLETED)
                .description(request.getDescription() != null ? request.getDescription() : "Deposit")
                .referenceType("DEPOSIT")
                .build();
        transactionRepository.save(txn);
        walletRepository.save(wallet);

        log.info("Deposited {} to wallet of user {}", amount, userId);
        return mapToResponse(wallet);
    }

    @Transactional
    public WalletResponse withdraw(UUID userId, WalletOperationRequest request) {
        UserWallet wallet = walletRepository.findAndLockByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        BigDecimal amount = request.getAmount();
        if (amount.compareTo(wallet.getAvailableBalance()) > 0) {
            throw new BadRequestException("Insufficient balance");
        }

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.withdraw(amount);

        WalletTransaction txn = WalletTransaction.builder()
                .transactionNumber(generateTxnNumber())
                .wallet(wallet)
                .type(WalletTransaction.TransactionType.WITHDRAWAL)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(wallet.getBalance())
                .currency(wallet.getCurrency())
                .status(WalletTransaction.TransactionStatus.COMPLETED)
                .description(request.getDescription() != null ? request.getDescription() : "Withdrawal")
                .referenceType("WITHDRAWAL")
                .build();
        transactionRepository.save(txn);
        walletRepository.save(wallet);

        log.info("Withdrawn {} from wallet of user {}", amount, userId);
        return mapToResponse(wallet);
    }

    @Transactional
    public WalletResponse payFromWallet(UUID userId, BigDecimal amount, String orderNumber) {
        UserWallet wallet = walletRepository.findAndLockByUserId(userId)
                .orElseThrow(() -> new ResourceNotFoundException("Wallet not found"));

        if (amount.compareTo(wallet.getAvailableBalance()) > 0) {
            throw new BadRequestException("Insufficient wallet balance");
        }

        BigDecimal balanceBefore = wallet.getBalance();
        wallet.spend(amount);

        WalletTransaction txn = WalletTransaction.builder()
                .transactionNumber(generateTxnNumber())
                .wallet(wallet)
                .type(WalletTransaction.TransactionType.PAYMENT)
                .amount(amount)
                .balanceBefore(balanceBefore)
                .balanceAfter(wallet.getBalance())
                .currency(wallet.getCurrency())
                .status(WalletTransaction.TransactionStatus.COMPLETED)
                .description("Payment for order " + orderNumber)
                .referenceType("ORDER")
                .build();
        transactionRepository.save(txn);
        walletRepository.save(wallet);

        log.info("Paid {} from wallet of user {} for order {}", amount, userId, orderNumber);
        return mapToResponse(wallet);
    }

    @Transactional(readOnly = true)
    public Page<WalletResponse.WalletTransactionResponse> getTransactions(UUID userId, Pageable pageable) {
        UserWallet wallet = getOrCreateWallet(userId);
        return transactionRepository.findByWalletIdOrderByCreatedAtDesc(wallet.getId(), pageable)
                .map(this::mapTxnToResponse);
    }

    // ==================== Helpers ====================

    private UserWallet getOrCreateWallet(UUID userId) {
        return walletRepository.findByUserId(userId)
                .orElseGet(() -> {
                    User user = userRepository.findById(userId)
                            .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
                    UserWallet wallet = UserWallet.builder()
                            .user(user)
                            .balance(BigDecimal.ZERO)
                            .frozenBalance(BigDecimal.ZERO)
                            .totalDeposited(BigDecimal.ZERO)
                            .totalWithdrawn(BigDecimal.ZERO)
                            .totalSpent(BigDecimal.ZERO)
                            .totalRefunded(BigDecimal.ZERO)
                            .currency("USD")
                            .isActive(true)
                            .pinEnabled(false)
                            .build();
                    return walletRepository.save(wallet);
                });
    }

    private WalletResponse mapToResponse(UserWallet wallet) {
        List<WalletTransaction> recentTxns = transactionRepository
                .findByWalletIdOrderByCreatedAtDesc(wallet.getId(), PageRequest.of(0, 10))
                .getContent();

        return WalletResponse.builder()
                .id(wallet.getId())
                .userId(wallet.getUser() != null ? wallet.getUser().getId() : null)
                .userName(wallet.getUser() != null ? wallet.getUser().getFullName() : null)
                .balance(wallet.getBalance())
                .frozenBalance(wallet.getFrozenBalance())
                .availableBalance(wallet.getAvailableBalance())
                .currency(wallet.getCurrency())
                .isActive(wallet.getIsActive())
                .totalDeposited(wallet.getTotalDeposited())
                .totalWithdrawn(wallet.getTotalWithdrawn())
                .totalSpent(wallet.getTotalSpent())
                .totalEarned(wallet.getTotalRefunded())
                .recentTransactions(recentTxns.stream().map(this::mapTxnToResponse).collect(Collectors.toList()))
                .createdAt(wallet.getCreatedAt())
                .updatedAt(wallet.getUpdatedAt())
                .build();
    }

    private WalletResponse.WalletTransactionResponse mapTxnToResponse(WalletTransaction txn) {
        return WalletResponse.WalletTransactionResponse.builder()
                .id(txn.getId())
                .transactionType(txn.getType().name())
                .amount(txn.getAmount())
                .balanceBefore(txn.getBalanceBefore())
                .balanceAfter(txn.getBalanceAfter())
                .status(txn.getStatus().name())
                .description(txn.getDescription())
                .referenceType(txn.getReferenceType())
                .referenceId(txn.getReferenceId() != null ? txn.getReferenceId().toString() : null)
                .createdAt(txn.getCreatedAt())
                .build();
    }

    private String generateTxnNumber() {
        return "TXN-" + System.currentTimeMillis() + "-" + UUID.randomUUID().toString().substring(0, 4).toUpperCase();
    }
}
