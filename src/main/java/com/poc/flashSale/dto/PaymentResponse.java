package com.poc.flashSale.dto;

import com.poc.flashSale.entity.Payment;

import java.time.Instant;

public record PaymentResponse(Long paymentId, Long cartItemId,
                              Payment.PaymentStatus status, Instant processedAt) {

    public static PaymentResponse from(Payment p) {
        return new PaymentResponse(p.getId(), p.getCartItemId(), p.getStatus(), p.getProcessedAt());
    }
}
