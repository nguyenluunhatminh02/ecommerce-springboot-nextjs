package com.ecommerce.service;

import com.ecommerce.dto.request.AddToCartRequest;
import com.ecommerce.dto.response.CartResponse;
import com.ecommerce.entity.*;
import com.ecommerce.exception.BadRequestException;
import com.ecommerce.exception.InsufficientStockException;
import com.ecommerce.exception.ResourceNotFoundException;
import com.ecommerce.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final ProductVariantRepository productVariantRepository;
    private final UserRepository userRepository;
    private final CouponRepository couponRepository;

    @Transactional
    public CartResponse addToCart(UUID userId, AddToCartRequest request) {
        Product product = productRepository.findByIdAndIsDeletedFalse(request.getProductId())
            .orElseThrow(() -> new ResourceNotFoundException("Product", "id", request.getProductId()));

        int availableQty = product.getQuantity();
        ProductVariant variant = null;

        if (request.getVariantId() != null) {
            variant = productVariantRepository.findById(request.getVariantId())
                .orElseThrow(() -> new ResourceNotFoundException("Variant", "id", request.getVariantId()));
            availableQty = variant.getQuantity();
        }

        if (request.getQuantity() > availableQty) {
            throw new InsufficientStockException(product.getName(), availableQty, request.getQuantity());
        }

        Cart cart = getOrCreateCart(userId);

        Optional<CartItem> existingItem = cart.getItems().stream()
            .filter(item -> item.getProduct().getId().equals(request.getProductId())
                && (request.getVariantId() == null || (item.getVariant() != null && item.getVariant().getId().equals(request.getVariantId()))))
            .findFirst();

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            int newQty = item.getQuantity() + request.getQuantity();
            if (newQty > availableQty) {
                throw new InsufficientStockException(product.getName(), availableQty, newQty);
            }
            item.setQuantity(newQty);
        } else {
            BigDecimal unitPrice = variant != null && variant.getPrice() != null ? variant.getPrice() : product.getPrice();
            CartItem item = CartItem.builder()
                .cart(cart)
                .product(product)
                .variant(variant)
                .quantity(request.getQuantity())
                .price(unitPrice)
                .build();
            cart.getItems().add(item);
        }

        recalculateCart(cart);
        cart = cartRepository.save(cart);
        log.info("Item added to cart for user: {}", userId);
        return mapToResponse(cart);
    }

    @Transactional
    public CartResponse updateCartItemQuantity(UUID userId, UUID cartItemId, int quantity) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem item = cart.getItems().stream()
            .filter(i -> i.getId().equals(cartItemId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        int available = item.getVariant() != null ? item.getVariant().getQuantity() : item.getProduct().getQuantity();
        if (quantity > available) {
            throw new InsufficientStockException(item.getProduct().getName(), available, quantity);
        }

        if (quantity <= 0) {
            cart.getItems().remove(item);
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
        }

        recalculateCart(cart);
        cart = cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Transactional
    public CartResponse removeCartItem(UUID userId, UUID cartItemId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));

        CartItem item = cart.getItems().stream()
            .filter(i -> i.getId().equals(cartItemId))
            .findFirst()
            .orElseThrow(() -> new ResourceNotFoundException("CartItem", "id", cartItemId));

        cart.getItems().remove(item);
        cartItemRepository.delete(item);
        recalculateCart(cart);
        cart = cartRepository.save(cart);
        log.info("Item removed from cart for user: {}", userId);
        return mapToResponse(cart);
    }

    @Transactional
    public CartResponse getCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseGet(() -> createNewCart(userId));
        return mapToResponse(cart);
    }

    @Transactional
    public void clearCart(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.getItems().clear();
        cart.setTotalAmount(BigDecimal.ZERO);
        cart.setTotalItems(0);
        cartRepository.save(cart);
        log.info("Cart cleared for user: {}", userId);
    }

    @Transactional(readOnly = true)
    public int getCartItemCount(UUID userId) {
        return cartRepository.findByUserId(userId)
            .map(cart -> cart.getItems().stream()
                .mapToInt(CartItem::getQuantity)
                .sum())
            .orElse(0);
    }

    @Transactional
    public CartResponse applyCoupon(UUID userId, String couponCode) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
            
        Coupon coupon = couponRepository.findByCodeAndIsActiveTrue(couponCode)
            .orElseThrow(() -> new BadRequestException("Invalid or expired coupon"));
            
        if (!coupon.isValid()) {
            throw new BadRequestException("Coupon is expired or fully used");
        }
        
        cart.setCouponCode(couponCode);
        recalculateCart(cart);
        cart = cartRepository.save(cart);
        return mapToResponse(cart);
    }

    @Transactional
    public CartResponse removeCoupon(UUID userId) {
        Cart cart = cartRepository.findByUserId(userId)
            .orElseThrow(() -> new ResourceNotFoundException("Cart not found"));
        cart.setCouponCode(null);
        cart.setDiscountAmount(BigDecimal.ZERO);
        recalculateCart(cart);
        cart = cartRepository.save(cart);
        return mapToResponse(cart);
    }

    private Cart getOrCreateCart(UUID userId) {
        return cartRepository.findByUserId(userId)
            .orElseGet(() -> createNewCart(userId));
    }

    private Cart createNewCart(UUID userId) {
        User user = userRepository.getReferenceById(userId);
        Cart cart = Cart.builder()
            .user(user)
            .totalAmount(BigDecimal.ZERO)
            .totalItems(0)
            .build();
        return cartRepository.save(cart);
    }

    private void recalculateCart(Cart cart) {
        BigDecimal subTotal = cart.getItems().stream()
            .map(CartItem::getSubtotal)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        int totalItems = cart.getItems().stream()
            .mapToInt(CartItem::getQuantity)
            .sum();

        if (cart.getCouponCode() != null) {
            couponRepository.findByCodeAndIsActiveTrue(cart.getCouponCode()).ifPresentOrElse(coupon -> {
                if (coupon.isValid() && (coupon.getMinOrderAmount() == null || subTotal.compareTo(coupon.getMinOrderAmount()) >= 0)) {
                    BigDecimal discount;
                    if ("PERCENTAGE".equals(coupon.getDiscountType().name())) {
                        discount = subTotal.multiply(coupon.getDiscountValue()).divide(BigDecimal.valueOf(100));
                        if (coupon.getMaxDiscountAmount() != null && discount.compareTo(coupon.getMaxDiscountAmount()) > 0) {
                            discount = coupon.getMaxDiscountAmount();
                        }
                    } else {
                        discount = coupon.getDiscountValue();
                    }
                    cart.setDiscountAmount(discount);
                } else {
                    cart.setDiscountAmount(BigDecimal.ZERO);
                }
            }, () -> cart.setDiscountAmount(BigDecimal.ZERO));
        } else {
            cart.setDiscountAmount(BigDecimal.ZERO);
        }
            
        BigDecimal finalTotal = subTotal;
        if (cart.getDiscountAmount() != null && cart.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            finalTotal = finalTotal.subtract(cart.getDiscountAmount());
            if (finalTotal.compareTo(BigDecimal.ZERO) < 0) finalTotal = BigDecimal.ZERO;  
        }

        cart.setTotalAmount(finalTotal);
        cart.setTotalItems(totalItems);
    }

    private CartResponse mapToResponse(Cart cart) {
        List<CartResponse.CartItemResponse> items = cart.getItems().stream()
            .map(item -> CartResponse.CartItemResponse.builder()
                .id(item.getId())
                .productId(item.getProduct().getId())
                .productName(item.getProduct().getName())
                .productSlug(item.getProduct().getSlug())
                .productImage(item.getProduct().getImages().isEmpty() ? null :
                    item.getProduct().getImages().stream()
                        .filter(ProductImage::getIsPrimary)
                        .findFirst()
                        .map(ProductImage::getUrl)
                        .orElse(item.getProduct().getImages().iterator().next().getUrl()))
                .variantId(item.getVariant() != null ? item.getVariant().getId() : null)
                .variantName(item.getVariant() != null ? item.getVariant().getName() : null)
                .shopId(item.getProduct().getShop() != null ? item.getProduct().getShop().getId() : null)
                .shopName(item.getProduct().getShop() != null ? item.getProduct().getShop().getName() : null)
                .shopSlug(item.getProduct().getShop() != null ? item.getProduct().getShop().getSlug() : null)
                .quantity(item.getQuantity())
                .price(item.getPrice())
                .subtotal(item.getSubtotal())
                .maxQuantity(item.getVariant() != null ? item.getVariant().getQuantity() : item.getProduct().getQuantity())
                .build())
            .toList();

        return CartResponse.builder()
            .id(cart.getId())
            .items(items)
            .totalItems(cart.getTotalItems())
            .total(cart.getTotalAmount())
            .discount(cart.getDiscountAmount())
            .couponCode(cart.getCouponCode())
            .build();
    }
}
