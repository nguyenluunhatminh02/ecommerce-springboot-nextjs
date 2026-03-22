package com.ecommerce.service;

import com.ecommerce.entity.ChatRoom;
import com.ecommerce.entity.Shop;
import com.ecommerce.entity.User;
import com.ecommerce.repository.ChatMessageRepository;
import com.ecommerce.repository.ChatRoomRepository;
import com.ecommerce.repository.ShopRepository;
import com.ecommerce.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessageSendingOperations;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatServiceTest {

    @Mock
    private ChatRoomRepository chatRoomRepository;

    @Mock
    private ChatMessageRepository chatMessageRepository;

    @Mock
    private SimpMessageSendingOperations messagingTemplate;

    @Mock
    private UserRepository userRepository;

    @Mock
    private ShopRepository shopRepository;

    @InjectMocks
    private ChatService chatService;

    @Test
    void getOrCreateRoomUsesShopOwnerAsSeller() {
        UUID buyerId = UUID.randomUUID();
        UUID shopId = UUID.randomUUID();
        UUID sellerId = UUID.randomUUID();

        User buyer = new User();
        buyer.setId(buyerId);

        User seller = new User();
        seller.setId(sellerId);

        Shop shop = new Shop();
        shop.setId(shopId);
        shop.setUser(seller);

        when(chatRoomRepository.findByBuyerIdAndShopId(buyerId, shopId)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(buyerId)).thenReturn(buyer);
        when(shopRepository.getReferenceById(shopId)).thenReturn(shop);
        when(chatRoomRepository.save(any(ChatRoom.class))).thenAnswer(invocation -> invocation.getArgument(0));

        ChatRoom room = chatService.getOrCreateRoom(buyerId, shopId);

        ArgumentCaptor<ChatRoom> captor = ArgumentCaptor.forClass(ChatRoom.class);
        verify(chatRoomRepository).save(captor.capture());
        assertThat(captor.getValue().getBuyer()).isSameAs(buyer);
        assertThat(captor.getValue().getSeller()).isSameAs(seller);
        assertThat(room.getSeller()).isSameAs(seller);
    }

    @Test
    void getOrCreateRoomRejectsOwnShop() {
        UUID buyerId = UUID.randomUUID();
        UUID shopId = UUID.randomUUID();

        User seller = new User();
        seller.setId(buyerId); // same as buyer!

        Shop shop = new Shop();
        shop.setId(shopId);
        shop.setUser(seller);

        when(chatRoomRepository.findByBuyerIdAndShopId(buyerId, shopId)).thenReturn(Optional.empty());
        when(userRepository.getReferenceById(buyerId)).thenReturn(seller);
        when(shopRepository.getReferenceById(shopId)).thenReturn(shop);

        assertThrows(RuntimeException.class, () -> chatService.getOrCreateRoom(buyerId, shopId));
        verify(chatRoomRepository, never()).save(any(ChatRoom.class));
    }

    @Test
    void markRoomAsRead_delegatesToRepository() {
        UUID roomId = UUID.randomUUID();
        UUID userId = UUID.randomUUID();

        when(chatMessageRepository.markRoomMessagesAsRead(eq(roomId), eq(userId), any())).thenReturn(3);

        int result = chatService.markRoomAsRead(roomId, userId);

        assertThat(result).isEqualTo(3);
        verify(chatMessageRepository).markRoomMessagesAsRead(eq(roomId), eq(userId), any());
    }

    @Test
    void getUnreadCountForUser_returnsRepositoryCount() {
        UUID userId = UUID.randomUUID();
        when(chatMessageRepository.countUnreadForUser(userId)).thenReturn(7L);

        long count = chatService.getUnreadCountForUser(userId);

        assertThat(count).isEqualTo(7L);
    }
}