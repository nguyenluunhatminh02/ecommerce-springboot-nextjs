package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateProductQuestionRequest {

    @NotNull(message = "Product ID is required")
    private UUID productId;

    @NotBlank(message = "Question is required")
    @Size(min = 10, max = 2000)
    private String question;

    private Boolean isAnonymous = false;
}
