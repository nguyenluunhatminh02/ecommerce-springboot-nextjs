package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateReturnRequestRequest {

    @NotNull(message = "Order ID is required")
    private UUID orderId;

    @NotEmpty(message = "At least one item is required")
    private List<ReturnItemRequest> items;

    @NotBlank(message = "Reason is required")
    @Size(max = 500)
    private String reason;

    private String reasonCategory; // DEFECTIVE, WRONG_ITEM, NOT_AS_DESCRIBED, CHANGED_MIND, SIZE_FIT, OTHER

    private String description;

    private List<String> imageUrls;

    @NotBlank(message = "Resolution type is required")
    private String resolutionType; // REFUND, EXCHANGE, STORE_CREDIT

    private Long exchangeProductId;

    private Long exchangeVariantId;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class ReturnItemRequest {

        @NotNull(message = "Order item ID is required")
        private Long orderItemId;

        @NotNull(message = "Quantity is required")
        @Positive
        private Integer quantity;

        private String reason;

        private String condition; // NEW, OPENED, USED, DAMAGED
    }
}
