package com.poc.flashSale.dto;

import com.poc.flashSale.entity.CartItem;

import java.time.Instant;

public record CartReservationResponse(Long cartItemId, String userId,
                                      CartItem.CartStatus status, Instant expiresAt) {

    public static CartReservationResponse from(CartItem c) {
        return new CartReservationResponse(c.getId(), c.getUserId(), c.getStatus(), c.getExpiresAt());
    }
}
