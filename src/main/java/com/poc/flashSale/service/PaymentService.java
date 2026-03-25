package com.poc.flashSale.service;

import com.poc.flashSale.dto.PaymentResponse;
import com.poc.flashSale.entity.CartItem;
import com.poc.flashSale.entity.Payment;
import com.poc.flashSale.exception.FlashSaleException;
import com.poc.flashSale.repository.CartItemRepository;
import com.poc.flashSale.repository.PaymentRepository;
import com.poc.flashSale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Random;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final CartItemRepository cartItemRepository;
    private final PaymentRepository paymentRepository;
    private final SaleRepository saleRepository;

    private final Random random = new Random();

    /**
     * Processes payment for a cart reservation.
     * Simulates a network call to an external gateway (30% failure rate).
     * On failure or expiry, inventory is returned immediately.
     */
    @Transactional
    public PaymentResponse processPayment(Long cartItemId, String userId) {
        CartItem cartItem = cartItemRepository.findByIdAndUserId(cartItemId, userId)
                .orElseThrow(() -> new IllegalArgumentException("Cart item not found for user"));

        if (cartItem.getStatus() == CartItem.CartStatus.PAID)
            throw new FlashSaleException("Already paid");

        if (cartItem.getStatus() == CartItem.CartStatus.EXPIRED || Instant.now().isAfter(cartItem.getExpiresAt())) {
            cartItem.setStatus(CartItem.CartStatus.EXPIRED);
            cartItemRepository.save(cartItem);
            throw new FlashSaleException("Reservation expired — payment window of 5 minutes has passed");
        }

        boolean paymentSucceeded = simulateGateway();
        Payment.PaymentStatus paymentStatus = paymentSucceeded
                ? Payment.PaymentStatus.SUCCESS
                : Payment.PaymentStatus.FAILED;

        if (paymentSucceeded) {
            cartItem.setStatus(CartItem.CartStatus.PAID);
        } else {
            // Return inventory so another user can buy
            cartItem.setStatus(CartItem.CartStatus.EXPIRED);
            returnInventory(cartItem.getSaleId());
            log.info("Payment failed for cartItem={}, inventory returned", cartItemId);
        }

        cartItemRepository.save(cartItem);
        Payment payment = paymentRepository.save(new Payment(cartItemId, userId, paymentStatus));
        return PaymentResponse.from(payment);
    }

    /** Simulates ~30% payment failure — replace with real gateway call in production. */
    private boolean simulateGateway() {
        try { Thread.sleep(200); } catch (InterruptedException ignored) {} // simulate network latency
        return random.nextInt(10) >= 3; // 70% success
    }

    private void returnInventory(Long saleId) {
        saleRepository.findByIdForUpdate(saleId).ifPresent(sale -> {
            sale.setRemainingInventory(sale.getRemainingInventory() + 1);
            saleRepository.save(sale);
        });
    }
}
