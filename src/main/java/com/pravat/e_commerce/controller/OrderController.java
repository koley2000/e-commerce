package com.pravat.e_commerce.controller;

import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.OrderDto;
import com.pravat.e_commerce.service.OrderService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping("/add-item")
    public ResponseEntity<String> addItemToOrder(@Valid @RequestBody OrderDto.AddItemRequest addItemRequest) {
        try {
            orderService.addItemToOrder(addItemRequest);
            return ResponseEntity.ok("Item added to order successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to add item to order");
        }
    }

    @GetMapping("/get-all-orders")
    public ResponseEntity<Page<OrderDto.OrderResponse>> getAllOrders(Pageable pageable) {
        try {
            Page<OrderDto.OrderResponse> orders = orderService.getAllOrders(pageable);
            return ResponseEntity.ok(orders);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch orders");
        }
    }

    @GetMapping("/get-order-byId")
    public ResponseEntity<OrderDto.OrderResponse> getOrderbyId(@RequestParam("id") UUID id) {
        try {
            OrderDto.OrderResponse orderResponse = orderService.getOrder(id);
            return ResponseEntity.ok(orderResponse);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch order");
        }

    }

    @PutMapping("/checkout")
    public ResponseEntity<String> checkoutOrder(@Valid @RequestBody OrderDto.CheckoutRequest checkoutRequest) {
        try {
            orderService.checkoutOrder(checkoutRequest.shippingAddressId());
            return ResponseEntity.ok("Order checked out successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to checkout order");
        }
    }

    @DeleteMapping("/remove-item")
    public ResponseEntity<String> removeItemFromOrder(@Valid @RequestBody OrderDto.RemoveOrderItemRequest removeRequest) {
        try {
            orderService.removeItemFromOrder(removeRequest.orderId(), removeRequest.productId());
            return ResponseEntity.ok("Item removed from order successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to remove item from order");
        }
    }

    @PutMapping("/cancel")
    public ResponseEntity<String> cancelOrder(@RequestParam("id") String id) {
        try {
            orderService.cancelOrder(UUID.fromString(id));
            return ResponseEntity.ok("Order cancelled successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid order id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to cancel order");
        }
    }
}
