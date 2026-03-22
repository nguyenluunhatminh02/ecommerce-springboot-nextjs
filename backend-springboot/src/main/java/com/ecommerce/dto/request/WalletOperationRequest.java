package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WalletOperationRequest {

    @NotNull(message = "Amount is required")
    @Positive
    private BigDecimal amount;

    @NotBlank(message = "Transaction type is required")
    private String transactionType; // DEPOSIT, WITHDRAWAL, TRANSFER

    private String description;

    private String paymentMethod; // CREDIT_CARD, DEBIT_CARD, BANK_TRANSFER, PAYPAL

    private String paymentReference;

    // For transfers
    private Long recipientUserId;

    private String currency = "USD";
}
