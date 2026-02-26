package com.pravat.e_commerce.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class CartDto {

    public record AddItemRequest(
        @NotNull(message = "Product ID cannot be null")
        UUID productId, 
        
        @NotNull(message = "Quantity cannot be null")
        @Positive(message = "Quantity must be positive")
        Integer quantity) {
    }

    public record RemoveCartItemRequest(
        @NotNull(message = "Cart ID cannot be null")
        UUID cartId, 
        
        @NotNull(message = "Product ID cannot be null")
        UUID productId) {
    }

    public record CartResponse(UUID cartId, 
        BigDecimal totalAmount,
        List<CartItemResponse> items) {}

    public record CartItemResponse(UUID productId, 
        String productName, 
        Integer quantity, 
        BigDecimal price,
        BigDecimal subtotal) {}
}
