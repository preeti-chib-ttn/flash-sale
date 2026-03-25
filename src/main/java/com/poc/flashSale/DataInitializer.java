package com.poc.flashSale;

import com.poc.flashSale.entity.Sale;
import com.poc.flashSale.repository.SaleRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final SaleRepository saleRepository;

    @Override
    public void run(String... args) {
        Sale sale = saleRepository.save(new Sale("XPhone", 10));
        log.info("Seeded flash sale: id={}, product={}, inventory={}",
                sale.getId(), sale.getProductName(), sale.getTotalInventory());
        log.info("Activate it: PATCH http://localhost:8080/sales/{}/activate", sale.getId());
    }
}
