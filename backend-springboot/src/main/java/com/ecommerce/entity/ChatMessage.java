package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "chat_messages", indexes = {
    @Index(name = "idx_chat_msg_room", columnList = "room_id"),
    @Index(name = "idx_chat_msg_sender", columnList = "sender_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ChatMessage extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private ChatRoom room;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private User sender;

    @Column(name = "message", columnDefinition = "TEXT")
    private String message;

    @Column(name = "message_type", length = 20)
    @Builder.Default
    private String messageType = "TEXT"; // TEXT, IMAGE, FILE, PRODUCT

    @Column(name = "attachment_url", length = 500)
    private String attachmentUrl;

    @Column(name = "product_id")
    private java.util.UUID productId;

    @Column(name = "is_read", nullable = false)
    @Builder.Default
    private Boolean isRead = false;

    @Column(name = "read_at")
    private java.time.LocalDateTime readAt;
}
