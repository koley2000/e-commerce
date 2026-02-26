package com.pravat.e_commerce.service;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.scheduling.annotation.Async;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.PaymentDto;
import com.pravat.e_commerce.enums.OrderStatus;
import com.pravat.e_commerce.enums.PaymentStatus;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.model.Payment;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.OrderRepository;
import com.pravat.e_commerce.repository.PaymentRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    private UUID getUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        return user.getId();
    }

    @Transactional
    public PaymentDto.PaymentIntentResponse createPaymentIntent(PaymentDto.PaymentIntentRequest request) {

        Order order = orderRepository.findById(request.orderId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order is not in a payable state");
        }

        Payment payment = paymentRepository.findByOrderId(order.getId()).orElse(null);

        if (payment != null) {
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order is already paid");
            }

            if (payment.getStatus() == PaymentStatus.FAILED) {
                payment.setStatus(PaymentStatus.PENDING);
                payment.setPaymentMethod(request.paymentMethod());
                payment.setPaymentReference("PAY_" + UUID.randomUUID().toString().substring(0, 8));
                payment.setCreatedAt(LocalDateTime.now());
                paymentRepository.save(payment);
            }

            // If it's already PENDING, just return the existing intent details.
        } else {
            payment = new Payment();
            payment.setOrder(order);
            payment.setAmount(order.getTotalAmount());
            payment.setPaymentMethod(request.paymentMethod());
            payment.setStatus(PaymentStatus.PENDING);
            payment.setPaymentReference("PAY_" + UUID.randomUUID().toString().substring(0, 8));
            payment.setCreatedAt(LocalDateTime.now());
            paymentRepository.save(payment);
        }

        processPayment(payment.getPaymentReference());

        return new PaymentDto.PaymentIntentResponse(
                payment.getPaymentReference(),
                "client_secret_" + payment.getPaymentReference(),
                payment.getAmount(),
                payment.getStatus());
    }

    @Async
    @Transactional
    public void processPayment(String paymentReference) {

        try {
            Thread.sleep(5000); // Simulate processing delay
        } catch (InterruptedException ignored) {
            // Thread.currentThread().interrupt();
        }

        Payment payment = paymentRepository.findByPaymentReference(paymentReference)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        if (payment.getStatus() != PaymentStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Payment is not in a confirmable state");
        }

        // Simulate payment processing based on simulateResult
        boolean isSuccess = Math.random() < 0.9; // 90% chance of success

        if (isSuccess) {
            payment.setStatus(PaymentStatus.SUCCESS);
            Order order = payment.getOrder();
            order.setStatus(OrderStatus.CONFIRMED);
            orderRepository.save(order);
        } else {
            payment.setStatus(PaymentStatus.FAILED);
        }

        paymentRepository.save(payment);
    }

    @Transactional(readOnly = true)
    public PaymentDto.PaymentStatusResponse getPaymentStatus(UUID orderId) {
        Payment payment = paymentRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Payment not found"));

        // Ensure the payment belongs to the authenticated user
        UUID userId = getUserId();
        Order order = payment.getOrder();

        if (!order.getCustomer().getId().equals(userId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied");
        }

        return new PaymentDto.PaymentStatusResponse(payment.getPaymentReference(), payment.getAmount(), payment.getStatus());
    }
}
