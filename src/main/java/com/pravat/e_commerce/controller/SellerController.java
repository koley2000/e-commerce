package com.pravat.e_commerce.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderItemResponse;
import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderResponse;
import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderSummary;
import com.pravat.e_commerce.dto.SellerOrderDto.UpdateOrderItemStatusRequest;
import com.pravat.e_commerce.service.SellerService;

import org.springframework.web.bind.annotation.RequestBody;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/seller")
@RequiredArgsConstructor
public class SellerController {

    private final SellerService sellerService;

    /**
     * Get all orders that need to be processed (PENDING and CONFIRMED status).
     * These are orders that the seller needs to fulfill.
     */
    @GetMapping("/orders-to-process")
    public ResponseEntity<List<SellerOrderItemResponse>> getOrdersToProcess() {
        try {
            List<SellerOrderItemResponse> orders = sellerService.getOrdersToProcess();
            return ResponseEntity.ok(orders);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch orders to process");
        }
    }

    /**
     * Get all orders for the seller's products.
     */
    @GetMapping("/orders")
    public ResponseEntity<List<SellerOrderItemResponse>> getAllOrders() {
        try {
            List<SellerOrderItemResponse> orders = sellerService.getAllSellerOrders();
            return ResponseEntity.ok(orders);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch seller orders");
        }
    }

    /**
     * Get orders filtered by a specific order ID.
     */
    @GetMapping("/orders-by-id")
    public ResponseEntity<List<SellerOrderResponse>> getOrdersById(@RequestParam("orderItemId") UUID orderItemId) {
        try {
            List<SellerOrderResponse> orders = sellerService.getOrdersItemById(orderItemId);
            return ResponseEntity.ok(orders);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order ID");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch orders by ID");
        }
    }

    /**
     * Get a summary of the seller's orders including counts and revenue.
     */
    @GetMapping("/dashboard")
    public ResponseEntity<SellerOrderSummary> getDashboard() {
        try {
            SellerOrderSummary summary = sellerService.getDashboard();
            return ResponseEntity.ok(summary);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch dashboard summary");
        }
    }

    @PutMapping("/process-order")
    public ResponseEntity<String> updateOrderItemStatus(
            @RequestParam("orderItemId") UUID orderItemId, 
            @Valid @RequestBody UpdateOrderItemStatusRequest request) {
        try {
            sellerService.processOrder(orderItemId, request.newStatus());
            return ResponseEntity.ok("Order item status updated successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order item ID or status");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update order item status");
        }
    }

    @PostMapping("/cancel-order")
    public ResponseEntity<String> cancelOrder(@RequestParam("orderItemId") UUID orderItemId) {
        try {
            sellerService.cancelOrder(orderItemId);
            return ResponseEntity.ok("Order item canceled successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order item ID");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to cancel order item");
        }
    }
}
