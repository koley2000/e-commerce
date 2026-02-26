package com.pravat.e_commerce.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.pravat.e_commerce.enums.PaymentMethod;
import com.pravat.e_commerce.enums.PaymentStatus;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PaymentDto {

    public record PaymentIntentRequest(
            @NotNull(message = "Order ID cannot be null")
            UUID orderId,
            
            @NotNull(message = "Payment method cannot be null")
            PaymentMethod paymentMethod) {
    }

    public record PaymentIntentResponse(
            String paymentReference,
            String clientSecret,
            BigDecimal amount,
            PaymentStatus status) {
    }

    public record PaymentStatusResponse(
            String paymentReference,
            BigDecimal amount,
            PaymentStatus status) {
    }

}
