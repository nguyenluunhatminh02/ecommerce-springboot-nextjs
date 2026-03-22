package com.ecommerce.dto.response;

import lombok.*;

import java.time.LocalDateTime;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class NewsletterResponse {
    private Long id;
    private String subject;
    private String content;
    private String previewText;
    private String fromName;
    private String fromEmail;
    private String replyToEmail;
    private String template;
    private String status; // DRAFT, SCHEDULED, SENDING, SENT, CANCELLED
    private Boolean isScheduled;
    private LocalDateTime scheduledAt;
    private LocalDateTime sentAt;
    private Integer totalRecipients;
    private Integer deliveredCount;
    private Integer openCount;
    private Integer clickCount;
    private Integer bounceCount;
    private Integer unsubscribeCount;
    private Double openRate;
    private Double clickRate;
    private Double bounceRate;
    private Double unsubscribeRate;
    private String campaignType;
    private Map<String, Object> metadata;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
