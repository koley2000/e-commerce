package com.pravat.e_commerce.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.pravat.e_commerce.enums.ProductStatus;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class ProductDto {

    public record ProductSummaryDto(
            @NotBlank(message = "Title cannot be blank")
            String title,
            
            String description,
            
            @NotBlank(message = "Category cannot be blank")
            String category,
            
            @NotNull(message = "Price cannot be null")
            @Positive(message = "Price must be positive")
            BigDecimal price,
            
            @NotNull(message = "Inventory count cannot be null")
            @Min(value = 0, message = "Inventory count must be at least 0")
            Integer inventoryCount,
            
            String imageUrl,
            ProductStatus status,
            boolean active
    ) {
    }

    public record GetProductDto(
            UUID id,
            String title,
            String description,
            String category,
            BigDecimal price,
            Integer inventoryCount,
            String imageUrl,
            ProductStatus status,
            boolean active
    ) {
    }
}
