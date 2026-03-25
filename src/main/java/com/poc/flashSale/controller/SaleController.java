package com.poc.flashSale.controller;

import com.poc.flashSale.dto.CreateSaleRequest;
import com.poc.flashSale.dto.SaleResponse;
import com.poc.flashSale.service.SaleService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/sales")
@RequiredArgsConstructor
public class SaleController {

    private final SaleService saleService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaleResponse createSale(@RequestBody CreateSaleRequest request) {
        return saleService.createSale(request);
    }

    @PatchMapping("/{saleId}/activate")
    public SaleResponse activateSale(@PathVariable Long saleId) {
        return saleService.activateSale(saleId);
    }

    @GetMapping("/{saleId}")
    public SaleResponse getSale(@PathVariable Long saleId) {
        return saleService.getSale(saleId);
    }
}
