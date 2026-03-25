package com.poc.flashSale.service;

import com.poc.flashSale.dto.CreateSaleRequest;
import com.poc.flashSale.dto.SaleResponse;
import com.poc.flashSale.entity.Sale;
import com.poc.flashSale.exception.FlashSaleException;
import com.poc.flashSale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class SaleService {

    private final SaleRepository saleRepository;

    @Transactional
    public SaleResponse createSale(CreateSaleRequest request) {
        if (request.inventory() <= 0) throw new IllegalArgumentException("Inventory must be positive");
        Sale sale = new Sale(request.productName(), request.inventory());
        return SaleResponse.from(saleRepository.save(sale));
    }

    @Transactional
    public SaleResponse activateSale(Long saleId) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + saleId));
        if (sale.getStatus() != Sale.SaleStatus.SCHEDULED)
            throw new FlashSaleException("Sale is not in SCHEDULED state");
        sale.setStatus(Sale.SaleStatus.ACTIVE);
        sale.setStartTime(Instant.now());
        return SaleResponse.from(saleRepository.save(sale));
    }

    @Transactional(readOnly = true)
    public SaleResponse getSale(Long saleId) {
        return saleRepository.findById(saleId)
                .map(SaleResponse::from)
                .orElseThrow(() -> new IllegalArgumentException("Sale not found: " + saleId));
    }
}
