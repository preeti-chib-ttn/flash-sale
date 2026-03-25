package com.poc.flashSale.dto;

import com.poc.flashSale.entity.Sale;

import java.time.Instant;

public record SaleResponse(Long id, String productName, int totalInventory,
                           int remainingInventory, Sale.SaleStatus status, Instant startTime) {

    public static SaleResponse from(Sale s) {
        return new SaleResponse(s.getId(), s.getProductName(),
                s.getTotalInventory(), s.getRemainingInventory(),
                s.getStatus(), s.getStartTime());
    }
}
