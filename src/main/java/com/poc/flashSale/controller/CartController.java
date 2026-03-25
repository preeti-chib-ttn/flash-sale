package com.poc.flashSale.controller;

import com.poc.flashSale.dto.CartReservationResponse;
import com.poc.flashSale.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales/{saleId}/cart")
@RequiredArgsConstructor
public class CartController {

    private final CartService cartService;

    /**
     * POST /sales/{saleId}/cart?userId=u1
     * Reserves one unit for the user. Returns 409 if sold out or already reserved.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CartReservationResponse reserve(@PathVariable Long saleId,
                                           @RequestParam String userId) {
        return cartService.reserve(saleId, userId);
    }
}
