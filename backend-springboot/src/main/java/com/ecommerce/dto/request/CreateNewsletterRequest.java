package com.ecommerce.dto.request;

import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreateNewsletterRequest {

    @NotBlank(message = "Subject is required")
    @Size(min = 2, max = 500)
    private String subject;

    @NotBlank(message = "Content is required")
    private String content;

    private String previewText;

    private String fromName;

    @Email
    private String fromEmail;

    @Email
    private String replyToEmail;

    private String template; // DEFAULT, PROMOTIONAL, INFORMATIONAL, WELCOME, CUSTOM

    private Boolean isScheduled = false;

    private LocalDateTime scheduledAt;

    // Targeting
    private List<String> targetSegments; // ALL, NEW_USERS, ACTIVE_BUYERS, INACTIVE, VIP, GENDER_MALE, GENDER_FEMALE

    private List<Long> targetUserIds;

    private Map<String, Object> metadata;

    private Boolean trackOpens = true;

    private Boolean trackClicks = true;

    private String campaignType; // REGULAR, AB_TEST, AUTOMATED

    // For A/B testing
    private String variantSubject;

    private String variantContent;

    @Min(10)
    @Max(50)
    private Integer testPercentage;
}
