package com.pravat.e_commerce.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import jakarta.validation.Valid;

import com.pravat.e_commerce.dto.CartDto;
import com.pravat.e_commerce.service.CartService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;




@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    
    private final CartService cartService;

    @PostMapping("/add-item")
    public ResponseEntity<?> addItemToCart(@Valid @RequestBody CartDto.AddItemRequest addItemRequest) {
        try {
            cartService.addItemToCart(addItemRequest);
            return ResponseEntity.ok("Item added to cart successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to add item to cart");
        }
    }

    @GetMapping("/get-cart")
    public ResponseEntity<CartDto.CartResponse> getCart() {
        try {
            CartDto.CartResponse cartResponse = cartService.getAllCart();
            if (cartResponse == null || cartResponse.items() == null || cartResponse.items().isEmpty()) {
                throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart is empty");
            }
            return ResponseEntity.ok(cartResponse);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch cart");
        }
    }
    
    @DeleteMapping("/remove-item")
    public ResponseEntity<String> removeItemFromCart(@Valid @RequestBody CartDto.RemoveCartItemRequest removeRequest) {
        try {
            cartService.removeItemFromCart(removeRequest.cartId(), removeRequest.productId());
            return ResponseEntity.ok("Item removed from cart successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to remove item from cart");
        }
    }

    @PostMapping("/do-order")
    public ResponseEntity<String> doOrder() {
        try {
            cartService.doOrder();
            return ResponseEntity.ok("Order placed successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to place order");
        }
    }
}
