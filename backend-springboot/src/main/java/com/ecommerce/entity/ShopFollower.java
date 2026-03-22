package com.ecommerce.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "shop_followers", indexes = {
    @Index(name = "idx_follower_user", columnList = "user_id"),
    @Index(name = "idx_follower_shop", columnList = "shop_id"),
    @Index(name = "idx_follower_unique", columnList = "user_id, shop_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ShopFollower extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "shop_id", nullable = false)
    private Shop shop;
}
