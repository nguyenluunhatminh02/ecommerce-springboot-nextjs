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
public class ProductQuestionResponse {
    private Long id;
    private UUID productId;
    private String productName;
    private String question;
    private Long askedByUserId;
    private String askedByUserName;
    private Boolean isAnonymous;
    private Boolean isAnswered;
    private Integer helpfulCount;
    private Integer reportCount;
    private List<AnswerResponse> answers;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Getter
    @Setter
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class AnswerResponse {
        private Long id;
        private String answer;
        private Long answeredByUserId;
        private String answeredByUserName;
        private Boolean isOfficial;
        private Boolean isVerifiedPurchaser;
        private Integer helpfulCount;
        private Integer reportCount;
        private LocalDateTime createdAt;
    }
}
