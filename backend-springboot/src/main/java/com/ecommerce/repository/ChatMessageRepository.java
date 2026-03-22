package com.ecommerce.repository;

import com.ecommerce.entity.ChatMessage;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.UUID;

@Repository
public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {
    Page<ChatMessage> findByRoomIdOrderByCreatedAtDesc(UUID roomId, Pageable pageable);

    @Modifying
    @Query("UPDATE ChatMessage m SET m.isRead = true, m.readAt = :now WHERE m.room.id = :roomId AND m.sender.id <> :userId AND m.isRead = false")
    int markRoomMessagesAsRead(@Param("roomId") UUID roomId, @Param("userId") UUID userId, @Param("now") LocalDateTime now);

    @Query("SELECT COUNT(m) FROM ChatMessage m WHERE m.room.id IN (SELECT r.id FROM ChatRoom r WHERE r.buyer.id = :userId OR r.seller.id = :userId) AND m.sender.id <> :userId AND m.isRead = false AND m.isDeleted = false")
    long countUnreadForUser(@Param("userId") UUID userId);
}
