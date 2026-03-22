package com.ecommerce.service;

import com.ecommerce.dto.request.AddToCartRequest;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CartServiceTest {

    @Mock private CartRepository cartRepository;
    @Mock private CartItemRepository cartItemRepository;
    @Mock private ProductRepository productRepository;
    @Mock private ProductVariantRepository productVariantRepository;
    @Mock private UserRepository userRepository;

    @InjectMocks
    private CartService cartService;

    private UUID userId;
    private User user;
    private Product product;
    private Cart cart;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = new User();
        user.setId(userId);

        product = Product.builder()
                .name("Test Product")
                .quantity(10)
                .price(new BigDecimal("100.00"))
                .build();
        product.setId(UUID.randomUUID());
        product.setIsDeleted(false);

        cart = Cart.builder()
                .user(user)
                .totalAmount(BigDecimal.ZERO)
                .totalItems(0)
                .build();
        cart.setId(UUID.randomUUID());
    }

    // ==================== addToCart ====================

    @Test
    void addToCart_addsNewItemWhenCartIsEmpty() {
        UUID productId = product.getId();

        AddToCartRequest request = AddToCartRequest.builder()
                .productId(productId)
                .quantity(2)
                .build();

        when(productRepository.findByIdAndIsDeletedFalse(productId)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.addToCart(userId, request);

        assertThat(cart.getItems()).hasSize(1);
        CartItem item = cart.getItems().get(0);
        assertThat(item.getQuantity()).isEqualTo(2);
        assertThat(item.getPrice()).isEqualByComparingTo("100.00");
    }

    @Test
    void addToCart_incrementsQuantityWhenItemAlreadyInCart() {
        UUID productId = product.getId();

        CartItem existingItem = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(3)
                .price(new BigDecimal("100.00"))
                .build();
        cart.getItems().add(existingItem);

        AddToCartRequest request = AddToCartRequest.builder()
                .productId(productId)
                .quantity(2)
                .build();

        when(productRepository.findByIdAndIsDeletedFalse(productId)).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.addToCart(userId, request);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    @Test
    void addToCart_throwsInsufficientStockWhenQuantityExceedsAvailable() {
        UUID productId = product.getId();
        product.setQuantity(3);

        AddToCartRequest request = AddToCartRequest.builder()
                .productId(productId)
                .quantity(10)
                .build();

        when(productRepository.findByIdAndIsDeletedFalse(productId)).thenReturn(Optional.of(product));

        assertThrows(InsufficientStockException.class, () ->
                cartService.addToCart(userId, request));

        verify(cartRepository, never()).save(any());
    }

    @Test
    void addToCart_throwsWhenProductNotFound() {
        UUID productId = UUID.randomUUID();

        AddToCartRequest request = AddToCartRequest.builder()
                .productId(productId)
                .quantity(1)
                .build();

        when(productRepository.findByIdAndIsDeletedFalse(productId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                cartService.addToCart(userId, request));
    }

    @Test
    void addToCart_usesVariantPriceAndStockWhenVariantSpecified() {
        UUID productId = product.getId();
        UUID variantId = UUID.randomUUID();

        ProductVariant variant = new ProductVariant();
        variant.setId(variantId);
        variant.setPrice(new BigDecimal("150.00"));
        variant.setQuantity(5);
        variant.setProduct(product);

        AddToCartRequest request = AddToCartRequest.builder()
                .productId(productId)
                .variantId(variantId)
                .quantity(2)
                .build();

        when(productRepository.findByIdAndIsDeletedFalse(productId)).thenReturn(Optional.of(product));
        when(productVariantRepository.findById(variantId)).thenReturn(Optional.of(variant));
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        CartResponse response = cartService.addToCart(userId, request);

        assertThat(cart.getItems()).hasSize(1);
        assertThat(cart.getItems().get(0).getPrice()).isEqualByComparingTo("150.00");
    }

    // ==================== updateCartItemQuantity ====================

    @Test
    void updateCartItemQuantity_updatesQuantityForExistingItem() {
        UUID cartItemId = UUID.randomUUID();

        CartItem item = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(2)
                .price(new BigDecimal("100.00"))
                .build();
        item.setId(cartItemId);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.updateCartItemQuantity(userId, cartItemId, 5);

        assertThat(item.getQuantity()).isEqualTo(5);
    }

    @Test
    void updateCartItemQuantity_removesItemWhenQuantityIsZero() {
        UUID cartItemId = UUID.randomUUID();

        CartItem item = CartItem.builder()
                .cart(cart)
                .product(product)
                .quantity(2)
                .price(new BigDecimal("100.00"))
                .build();
        item.setId(cartItemId);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));
        when(cartRepository.save(any(Cart.class))).thenAnswer(inv -> inv.getArgument(0));

        cartService.updateCartItemQuantity(userId, cartItemId, 0);

        assertThat(cart.getItems()).isEmpty();
        verify(cartItemRepository).delete(item);
    }

    @Test
    void updateCartItemQuantity_throwsWhenExceedsStock() {
        UUID cartItemId = UUID.randomUUID();
        product.setQuantity(3);

        CartItem item = CartItem.builder()
                .cart(cart).product(product).quantity(1).price(new BigDecimal("100.00")).build();
        item.setId(cartItemId);
        cart.getItems().add(item);

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));

        assertThrows(InsufficientStockException.class, () ->
                cartService.updateCartItemQuantity(userId, cartItemId, 10));
    }

    // ==================== clearCart ====================

    @Test
    void clearCart_clearsAllItemsAndResetsTotal() {
        CartItem item = CartItem.builder()
                .cart(cart).product(product).quantity(2).price(new BigDecimal("100.00")).build();
        cart.getItems().add(item);

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));

        cartService.clearCart(userId);

        assertThat(cart.getItems()).isEmpty();
        assertThat(cart.getTotalAmount()).isEqualByComparingTo(BigDecimal.ZERO);
        assertThat(cart.getTotalItems()).isEqualTo(0);
        verify(cartRepository).save(cart);
    }

    @Test
    void clearCart_throwsWhenCartNotFound() {
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () ->
                cartService.clearCart(userId));
    }

    // ==================== getCartItemCount ====================

    @Test
    void getCartItemCount_returnsTotalQuantityAcrossAllItems() {
        CartItem item1 = CartItem.builder().cart(cart).product(product).quantity(2).price(BigDecimal.TEN).build();
        CartItem item2 = CartItem.builder().cart(cart).product(product).quantity(3).price(BigDecimal.TEN).build();
        cart.getItems().addAll(java.util.List.of(item1, item2));

        when(cartRepository.findByUserId(userId)).thenReturn(Optional.of(cart));

        int count = cartService.getCartItemCount(userId);

        assertThat(count).isEqualTo(5);
    }

    @Test
    void getCartItemCount_returnsZeroWhenCartNotFound() {
        when(cartRepository.findByUserId(userId)).thenReturn(Optional.empty());

        int count = cartService.getCartItemCount(userId);

        assertThat(count).isEqualTo(0);
    }
}
