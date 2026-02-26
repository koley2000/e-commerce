package com.pravat.e_commerce.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.CartDto;
import com.pravat.e_commerce.dto.OrderDto;
import com.pravat.e_commerce.dto.CartDto.AddItemRequest;
import com.pravat.e_commerce.model.Cart;
import com.pravat.e_commerce.model.CartItem;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.model.Product;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.CartItemRepository;
import com.pravat.e_commerce.repository.CartRepository;
import com.pravat.e_commerce.repository.ProductRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final OrderService orderService;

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
    public Cart addItemToCart(AddItemRequest request) {
        UUID customerId = getUserId();
        Cart cart = cartRepository.findByCustomerId(customerId);

        if (cart == null) {
            Cart newCart = new Cart();
            User user = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
            newCart.setCustomer(user);
            cart = cartRepository.save(newCart);
        }

        Product product = productRepository.findById(request.productId())
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Optional<CartItem> existingItemOpt = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(request.productId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            CartItem existingItem = existingItemOpt.get();
            existingItem.setQuantity(existingItem.getQuantity() + request.quantity());
            cartItemRepository.save(existingItem);
        } else {
            CartItem newItem = new CartItem();
            newItem.setCart(cart);
            newItem.setProduct(product);
            newItem.setQuantity(request.quantity());
            cart.getItems().add(cartItemRepository.save(newItem));
        }

        calculateCartTotal(cart);
        return cartRepository.save(cart);
    }

    @Transactional
    public Cart removeItemFromCart(UUID cartId, UUID productId) {
        UUID customerId = getUserId();
        Cart cart = cartRepository.findByIdAndCustomerId(cartId, customerId).stream()
                .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found"));

        CartItem itemToRemove = cart.getItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found in cart"));

        cart.getItems().remove(itemToRemove);
        cartItemRepository.delete(itemToRemove);

        calculateCartTotal(cart);
        return cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public CartDto.CartResponse getAllCart() {
        UUID customerId = getUserId();
        Cart cart = cartRepository.findByCustomerId(customerId);
        if (cart == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found");
        }
        return toCartResponse(cart);

    }

    @Transactional
    public void doOrder() {
        Cart cart = cartRepository.findByCustomerId(getUserId());

        if (cart == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cart not found");
        }

        Order order = null;
        for (CartItem item : cart.getItems()) {
            order = orderService
                    .addItemToOrder(new OrderDto.AddItemRequest(item.getProduct().getId(), item.getQuantity()));
        }

        if (order == null) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to create order from cart");
        } else {
            cart.getItems().clear();
            cart.setTotalAmount(BigDecimal.ZERO);
            cartRepository.save(cart);
        }
    }


    
    // --- Helpers ---

    private void calculateCartTotal(Cart cart) {
        List<CartItem> items = cart.getItems();
        BigDecimal total = items.stream()
                .map(item -> item.getProduct().getPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        cart.setTotalAmount(total);
    }

    private CartDto.CartResponse toCartResponse(Cart cart) {
        List<CartDto.CartItemResponse> items = cart.getItems() == null
                ? List.of()
                : cart.getItems().stream()
                        .map(item -> {
                            Product product = item.getProduct();
                            BigDecimal price = product.getPrice() == null ? BigDecimal.ZERO : product.getPrice();
                            Integer quantityObj = item.getQuantity();
                            int quantity = quantityObj == null ? 0 : quantityObj;
                            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));

                            return new CartDto.CartItemResponse(
                                    product.getId(),
                                    product.getTitle(),
                                    quantity,
                                    price,
                                    subtotal);
                        })
                        .toList();
        return new CartDto.CartResponse(cart.getId(), cart.getTotalAmount(), items);
    }

}
