package com.ecommerce.service;

import com.ecommerce.entity.*;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.ChatMessageRepository;
import com.ecommerce.repository.ChatRoomRepository;
import com.ecommerce.repository.ShopRepository;
import com.ecommerce.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.messaging.simp.SimpMessageSendingOperations;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ChatService {

    private final ChatRoomRepository chatRoomRepository;
    private final ChatMessageRepository chatMessageRepository;
    private final SimpMessageSendingOperations messagingTemplate;
    private final UserRepository userRepository;
    private final ShopRepository shopRepository;

    @Transactional
    public ChatRoom getOrCreateRoom(UUID buyerId, UUID shopId) {
        // Repository has findByBuyerIdAndShopId
        return chatRoomRepository.findByBuyerIdAndShopId(buyerId, shopId)
                .orElseGet(() -> {
                    User buyer = userRepository.getReferenceById(buyerId);
                    Shop shop = shopRepository.getReferenceById(shopId);
                    User seller = shop.getUser();

                    if (seller == null) {
                        throw new ResourceNotFoundException("Shop owner", "shopId", shopId);
                    }

                    if (seller.getId().equals(buyerId)) {
                        throw new RuntimeException("Buyer cannot create a chat room with their own shop");
                    }

                    ChatRoom room = ChatRoom.builder()
                            .buyer(buyer)
                            .seller(seller)
                            .shop(shop)
                            .isActive(true)
                            .build();

                    room = chatRoomRepository.save(room);
                    log.info("Chat room created for buyer {} and shop {}", buyerId, shopId);
                    return room;
                });
    }

    @Transactional
    public ChatMessage sendMessage(UUID roomId, UUID senderId, String content, String messageType) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatRoom", "id", roomId));

        User sender = userRepository.getReferenceById(senderId);

        // ChatMessage entity uses 'room' and 'message' fields
        ChatMessage message = ChatMessage.builder()
                .room(room)
                .sender(sender)
                .message(content)
                .messageType(messageType != null ? messageType : "TEXT")
                .isRead(false)
                .build();

        message = chatMessageRepository.save(message);

        // Update room's last message
        room.setLastMessage(content);
        room.setLastMessageAt(LocalDateTime.now());
        chatRoomRepository.save(room);

        // Send via WebSocket
        UUID recipientId = senderId.equals(room.getBuyer().getId())
                ? room.getSeller().getId()
                : room.getBuyer().getId();

        messagingTemplate.convertAndSendToUser(
                recipientId.toString(),
                "/queue/messages",
                Map.of(
                        "roomId", roomId.toString(),
                        "senderId", senderId.toString(),
                        "content", content,
                        "messageType", messageType != null ? messageType : "TEXT",
                        "createdAt", LocalDateTime.now().toString()
                )
        );

        log.debug("Message sent in room {} by user {}", roomId, senderId);
        return message;
    }

    @Transactional(readOnly = true)
    public Page<ChatMessage> getRoomMessages(UUID roomId, Pageable pageable) {
        // ChatMessageRepository has findByRoomIdOrderByCreatedAtDesc
        return chatMessageRepository.findByRoomIdOrderByCreatedAtDesc(roomId, pageable);
    }

    @Transactional(readOnly = true)
    public List<ChatRoom> getBuyerRooms(UUID buyerId) {
        return chatRoomRepository.findByBuyerIdAndIsActiveTrueOrderByLastMessageAtDesc(buyerId);
    }

    @Transactional(readOnly = true)
    public List<ChatRoom> getSellerRooms(UUID sellerId) {
        return chatRoomRepository.findBySellerIdAndIsActiveTrueOrderByLastMessageAtDesc(sellerId);
    }

    @Transactional(readOnly = true)
    public List<ChatRoom> getUserRooms(UUID userId) {
        List<ChatRoom> rooms = new ArrayList<>();
        rooms.addAll(chatRoomRepository.findByBuyerIdAndIsActiveTrueOrderByLastMessageAtDesc(userId));
        rooms.addAll(chatRoomRepository.findBySellerIdAndIsActiveTrueOrderByLastMessageAtDesc(userId));
        return rooms;
    }

    @Transactional
    public void deleteMessage(UUID messageId, UUID userId) {
        ChatMessage message = chatMessageRepository.findById(messageId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatMessage", "id", messageId));

        if (!message.getSender().getId().equals(userId)) {
            throw new RuntimeException("Cannot delete other user's message");
        }

        message.setIsDeleted(true);
        message.setMessage("This message was deleted");
        chatMessageRepository.save(message);
    }

    @Transactional
    public void closeRoom(UUID roomId) {
        ChatRoom room = chatRoomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException("ChatRoom", "id", roomId));
        room.setIsActive(false);
        chatRoomRepository.save(room);
    }

    @Transactional
    public int markRoomAsRead(UUID roomId, UUID userId) {
        return chatMessageRepository.markRoomMessagesAsRead(roomId, userId, java.time.LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public long getUnreadCountForUser(UUID userId) {
        return chatMessageRepository.countUnreadForUser(userId);
    }

    public void sendTypingIndicator(UUID roomId, UUID userId, boolean isTyping) {
        ChatRoom room = chatRoomRepository.findById(roomId).orElse(null);
        if (room == null) return;

        UUID recipientId = userId.equals(room.getBuyer().getId())
                ? room.getSeller().getId()
                : room.getBuyer().getId();

        messagingTemplate.convertAndSendToUser(
                recipientId.toString(),
                "/queue/typing",
                Map.of(
                        "roomId", roomId.toString(),
                        "userId", userId.toString(),
                        "isTyping", isTyping
                )
        );
    }
}
