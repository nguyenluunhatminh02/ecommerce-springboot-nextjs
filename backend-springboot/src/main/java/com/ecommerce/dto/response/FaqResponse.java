package com.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FaqResponse {
    private Long id;
    private String question;
    private String answer;
    private Long categoryId;
    private String categoryName;
    private Integer sortOrder;
    private Boolean isActive;
    private Boolean isFeatured;
    private String tags;
    private Integer viewCount;
    private Integer helpfulCount;
    private Integer notHelpfulCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
