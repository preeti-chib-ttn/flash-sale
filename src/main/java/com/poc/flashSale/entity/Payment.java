package com.poc.flashSale.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "payment")
@Getter @Setter @NoArgsConstructor
public class Payment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long cartItemId;

    private String userId;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private Instant processedAt;

    public enum PaymentStatus { SUCCESS, FAILED }

    public Payment(Long cartItemId, String userId, PaymentStatus status) {
        this.cartItemId = cartItemId;
        this.userId = userId;
        this.status = status;
        this.processedAt = Instant.now();
    }
}
