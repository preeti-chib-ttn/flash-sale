package com.poc.flashSale.controller;

import com.poc.flashSale.dto.PaymentResponse;
import com.poc.flashSale.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    /**
     * POST /payments?cartItemId=1&userId=u1
     * Simulates external gateway call. Returns 409 on failure/expiry.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PaymentResponse pay(@RequestParam Long cartItemId,
                               @RequestParam String userId) {
        return paymentService.processPayment(cartItemId, userId);
    }
}
