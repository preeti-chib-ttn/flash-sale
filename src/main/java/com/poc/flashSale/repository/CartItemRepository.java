package com.poc.flashSale.repository;

import com.poc.flashSale.entity.CartItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

public interface CartItemRepository extends JpaRepository<CartItem, Long> {

    boolean existsByUserIdAndSaleIdAndStatusIn(String userId, Long saleId, List<CartItem.CartStatus> statuses);

    Optional<CartItem> findByIdAndUserId(Long id, String userId);

    // Finds RESERVED items whose payment window has lapsed
    @Query("SELECT c FROM CartItem c WHERE c.status = 'RESERVED' AND c.expiresAt < :now")
    List<CartItem> findExpired(Instant now);
}
