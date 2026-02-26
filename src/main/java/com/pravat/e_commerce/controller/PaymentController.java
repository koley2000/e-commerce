package com.pravat.e_commerce.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.PaymentDto;
import com.pravat.e_commerce.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create-intent")
    public ResponseEntity<PaymentDto.PaymentIntentResponse> createPaymentIntent(@Valid @RequestBody PaymentDto.PaymentIntentRequest request) {
        try {
            PaymentDto.PaymentIntentResponse response = paymentService.createPaymentIntent(request);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        }
    }

    @GetMapping("/status/{orderId}")
    public ResponseEntity<PaymentDto.PaymentStatusResponse> getPaymentStatus(@PathVariable UUID orderId) {
        try {
            PaymentDto.PaymentStatusResponse response = paymentService.getPaymentStatus(orderId);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        }
    }
}
