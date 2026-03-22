package com.ecommerce.controller;

import com.ecommerce.dto.response.ApiResponse;
import com.ecommerce.entity.ChatMessage;
import com.ecommerce.entity.ChatRoom;
import com.ecommerce.security.CurrentUser;
import com.ecommerce.security.UserPrincipal;
import com.ecommerce.service.ChatService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatService chatService;

    @PostMapping("/rooms")
    public ResponseEntity<ApiResponse<ChatRoom>> getOrCreateRoom(
            @CurrentUser UserPrincipal principal,
            @RequestParam UUID shopId) {
        ChatRoom room = chatService.getOrCreateRoom(principal.getId(), shopId);
        return ResponseEntity.ok(ApiResponse.success(room));
    }

    @GetMapping("/rooms")
    public ResponseEntity<ApiResponse<List<ChatRoom>>> getMyRooms(@CurrentUser UserPrincipal principal) {
        return ResponseEntity.ok(ApiResponse.success(chatService.getUserRooms(principal.getId())));
    }

    @GetMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ApiResponse<Page<ChatMessage>>> getRoomMessages(
            @PathVariable UUID roomId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "50") int size) {
        return ResponseEntity.ok(ApiResponse.success(
                chatService.getRoomMessages(roomId, PageRequest.of(page, size))));
    }

    @PostMapping("/rooms/{roomId}/messages")
    public ResponseEntity<ApiResponse<ChatMessage>> sendMessage(
            @PathVariable UUID roomId,
            @CurrentUser UserPrincipal principal,
            @RequestParam String content,
            @RequestParam(defaultValue = "TEXT") String type) {
        ChatMessage message = chatService.sendMessage(roomId, principal.getId(), content, type);
        return ResponseEntity.ok(ApiResponse.success(message));
    }

    @DeleteMapping("/messages/{messageId}")
    public ResponseEntity<ApiResponse<Void>> deleteMessage(
            @PathVariable UUID messageId,
            @CurrentUser UserPrincipal principal) {
        chatService.deleteMessage(messageId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success("Message deleted", null));
    }

    @PutMapping("/rooms/{roomId}/close")
    public ResponseEntity<ApiResponse<Void>> closeRoom(@PathVariable UUID roomId) {
        chatService.closeRoom(roomId);
        return ResponseEntity.ok(ApiResponse.success("Room closed", null));
    }

    @PutMapping("/rooms/{roomId}/read")
    public ResponseEntity<ApiResponse<Integer>> markRoomAsRead(
            @PathVariable UUID roomId,
            @CurrentUser UserPrincipal principal) {
        int updated = chatService.markRoomAsRead(roomId, principal.getId());
        return ResponseEntity.ok(ApiResponse.success(updated));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<ApiResponse<Long>> getUnreadCount(@CurrentUser UserPrincipal principal) {
        long count = chatService.getUnreadCountForUser(principal.getId());
        return ResponseEntity.ok(ApiResponse.success(count));
    }

    // WebSocket handlers
    @MessageMapping("/chat.send/{roomId}")
    public void handleWebSocketMessage(
            @DestinationVariable UUID roomId,
            @Payload Map<String, String> payload,
            Principal principal) {
        UUID senderId = UUID.fromString(principal.getName());
        chatService.sendMessage(roomId, senderId, payload.get("content"), payload.get("type"));
    }

    @MessageMapping("/chat.typing/{roomId}")
    public void handleTypingIndicator(
            @DestinationVariable UUID roomId,
            @Payload Map<String, Object> payload,
            Principal principal) {
        UUID userId = UUID.fromString(principal.getName());
        boolean isTyping = (boolean) payload.getOrDefault("isTyping", false);
        chatService.sendTypingIndicator(roomId, userId, isTyping);
    }
}
