package com.pravat.e_commerce.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class OrderDto {

    public record AddItemRequest(
        @NotNull(message = "Product ID cannot be null")
        UUID productId, 
        
        @NotNull(message = "Quantity cannot be null")
        @Positive(message = "Quantity must be positive")
        Integer quantity) {}

    public record CheckoutRequest(
        @NotNull(message = "Shipping address ID cannot be null")
        UUID shippingAddressId) {}

    public record RemoveOrderItemRequest(
        @NotNull(message = "Order ID cannot be null")
        UUID orderId, 
        
        @NotNull(message = "Product ID cannot be null")
        UUID productId) {}

    public record OrderResponse(UUID orderId, 
        String orderNumber, 
        String status, 
        BigDecimal totalAmount,
        List<OrderItemResponse> items) {}

    public record OrderItemResponse(UUID productId, 
        String productName, 
        Integer quantity, 
        BigDecimal price,
        BigDecimal subtotal) {}

}
