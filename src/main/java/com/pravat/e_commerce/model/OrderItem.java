package com.pravat.e_commerce.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "order_items")
public class OrderItem {
   
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "order_id")
    private Order order; // Foreign Key to Orders [cite: 41]

    @ManyToOne
    @JoinColumn(name = "product_id")
    private Product product; // Foreign Key to Products [cite: 42]]

    private Integer quantity; // [cite: 44]
    
    // Price snapshot at purchase; do not rely on current product table [cite: 45]
    private BigDecimal price;

}
