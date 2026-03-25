package com.poc.flashSale.service;

import com.poc.flashSale.dto.CartReservationResponse;
import com.poc.flashSale.entity.CartItem;
import com.poc.flashSale.entity.Sale;
import com.poc.flashSale.exception.FlashSaleException;
import com.poc.flashSale.repository.CartItemRepository;
import com.poc.flashSale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
@Service
@EnableScheduling
@RequiredArgsConstructor
public class CartService {

    static final int RESERVATION_MINUTES = 5;

    private final SaleRepository saleRepository;
    private final CartItemRepository cartItemRepository;

    /**
     * Reserves one unit of inventory for the user.
     * Uses SELECT FOR UPDATE on the Sale row — lock is held only for the duration
     * of the inventory decrement, NOT during payment, keeping lock contention minimal.
     */
    @Transactional
    public CartReservationResponse reserve(Long saleId, String userId) {
        // Guard: one reservation per user per sale
        boolean alreadyReserved = cartItemRepository.existsByUserIdAndSaleIdAndStatusIn(
                userId, saleId, List.of(CartItem.CartStatus.RESERVED, CartItem.CartStatus.PAID));
        if (alreadyReserved) throw new FlashSaleException("User already has a reservation for this sale");

        // Pessimistic lock — prevents concurrent oversell
        Sale sale = saleRepository.findByIdForUpdate(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + saleId));

        if (sale.getStatus() != Sale.SaleStatus.ACTIVE)
            throw new FlashSaleException("Sale is not active");
        if (sale.getRemainingInventory() <= 0)
            throw new FlashSaleException("Sold out — no inventory remaining");

        sale.setRemainingInventory(sale.getRemainingInventory() - 1);
        saleRepository.save(sale);

        Instant now = Instant.now();
        CartItem cartItem = new CartItem(saleId, userId, now, now.plus(RESERVATION_MINUTES, ChronoUnit.MINUTES));
        return CartReservationResponse.from(cartItemRepository.save(cartItem));
    }

    /**
     * Scheduled every 60 seconds: reclaims inventory for expired reservations.
     * This is the "payment window lapsed" path — inventory is returned so other users can buy.
     */
    @Scheduled(fixedDelay = 60_000)
    @Transactional
    public void reclaimExpiredReservations() {
        List<CartItem> expired = cartItemRepository.findExpired(Instant.now());
        if (expired.isEmpty()) return;

        for (CartItem item : expired) {
            item.setStatus(CartItem.CartStatus.EXPIRED);
            // Return inventory — brief lock per sale row
            saleRepository.findByIdForUpdate(item.getSaleId()).ifPresent(sale -> {
                sale.setRemainingInventory(sale.getRemainingInventory() + 1);
                saleRepository.save(sale);
            });
        }
        cartItemRepository.saveAll(expired);
        log.info("Reclaimed {} expired reservations", expired.size());
    }
}
