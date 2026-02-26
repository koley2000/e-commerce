package com.pravat.e_commerce.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import com.pravat.e_commerce.enums.OrderStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SellerOrderDto {

    public record SellerOrderItemResponse(
        UUID orderItemId,
        UUID orderId,
        String orderNumber,
        OrderStatus orderStatus,
        UUID productId,
        String productTitle,
        Integer quantity,
        BigDecimal price,
        BigDecimal subtotal
    ) {}

    public record SellerOrderResponse(
        List<SellerOrderItemResponse> orderItems,   
        CustomerInfo customer,
        AddressInfo shippingAddress
    ) {}

    public record CustomerInfo(
        UUID customerId,
        String name,
        String email,
        Long phone
    ) {}

    public record AddressInfo(
        String street,
        String city,
        String state,
        Long zipCode,
        String country
    ) {}

    public record SellerOrderSummary(
        int totalPendingOrders,
        int totalConfirmedOrders,
        int totalItemsToProcess,
        BigDecimal totalRevenue,
        List<SellerOrderItemResponse> orderItems
    ) {}

    public record UpdateOrderItemStatusRequest(
        @NotNull(message = "Order status cannot be null")
        OrderStatus newStatus
    ) {}
}
