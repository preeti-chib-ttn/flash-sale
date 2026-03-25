package com.poc.flashSale.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "cart_item")
@Getter @Setter @NoArgsConstructor
public class CartItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long saleId;

    private String userId;

    @Enumerated(EnumType.STRING)
    private CartStatus status;

    private Instant reservedAt;

    private Instant expiresAt;

    public enum CartStatus { RESERVED, PAID, EXPIRED }

    public CartItem(Long saleId, String userId, Instant reservedAt, Instant expiresAt) {
        this.saleId = saleId;
        this.userId = userId;
        this.reservedAt = reservedAt;
        this.expiresAt = expiresAt;
        this.status = CartStatus.RESERVED;
    }
}
