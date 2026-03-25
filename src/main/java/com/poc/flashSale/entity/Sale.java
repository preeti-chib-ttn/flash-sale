package com.poc.flashSale.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "sale")
@Getter @Setter @NoArgsConstructor
public class Sale {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String productName;

    private int totalInventory;

    private int remainingInventory;

    @Enumerated(EnumType.STRING)
    private SaleStatus status;

    private Instant startTime;

    public enum SaleStatus { SCHEDULED, ACTIVE, ENDED }

    public Sale(String productName, int inventory) {
        this.productName = productName;
        this.totalInventory = inventory;
        this.remainingInventory = inventory;
        this.status = SaleStatus.SCHEDULED;
    }
}
