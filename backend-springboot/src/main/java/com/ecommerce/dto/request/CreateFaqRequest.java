package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import java.util.UUID;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateFaqRequest {

    @NotBlank(message = "Question is required")
    @Size(min = 5, max = 500)
    private String question;

    @NotBlank(message = "Answer is required")
    @Size(min = 10, max = 10000)
    private String answer;

    private Long categoryId;

    private String categoryName; // used when creating new category inline

    private Integer sortOrder;

    private Boolean isActive = true;

    private Boolean isFeatured = false;

    private String tags;
}
