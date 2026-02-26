package com.pravat.e_commerce.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.OrderDto;
import com.pravat.e_commerce.enums.OrderStatus;
import com.pravat.e_commerce.model.Address;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.model.OrderItem;
import com.pravat.e_commerce.model.Product;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.AddressRepository;
import com.pravat.e_commerce.repository.OrderItemRepository;
import com.pravat.e_commerce.repository.OrderRepository;
import com.pravat.e_commerce.repository.ProductRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final AddressRepository addressRepository;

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
    public Order addItemToOrder(OrderDto.AddItemRequest addRequest) {
        UUID customerId = getUserId();
        Order order = orderRepository.findFirstByCustomerIdAndStatus(customerId, OrderStatus.PENDING).stream()
                .findFirst()
                .orElseGet(() -> createNewOrder(customerId));

        if (order.getOrderItems() == null) {
            order.setOrderItems(new ArrayList<>());
        }

        // If this is a brand new order, persist it first so OrderItems don't reference
        // a transient Order.
        if (order.getId() == null) {
            order = orderRepository.save(order);
        }

        Product product = productRepository.findById(addRequest.productId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Optional<OrderItem> existingItemOpt = order.getOrderItems().stream()
                .filter(item -> item.getProduct().getId().equals(product.getId()))
                .findFirst();

        if (existingItemOpt.isPresent()) {
            OrderItem existingItem = existingItemOpt.get();
            Integer existingQtyValue = existingItem.getQuantity();
            Integer existingQty = existingQtyValue == null ? 0 : existingQtyValue;
            Integer addQtyValue = addRequest.quantity();
            Integer addQty = addQtyValue == null ? 0 : addQtyValue;

            existingItem.setQuantity(existingQty + addQty);
            existingItem.setPrice(product.getPrice());
        } else {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(addRequest.quantity());
            orderItem.setPrice(product.getPrice());
            order.getOrderItems().add(orderItem);
        }

        recalculateOrderTotal(order);
        return orderRepository.save(order);
    }

    @Transactional
    public Order checkoutOrder(UUID shippingAddressId) {
        UUID customerId = getUserId();
        Order order = orderRepository.findFirstByCustomerIdAndStatus(customerId, OrderStatus.PENDING)
                .stream()
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getStatus() != OrderStatus.PENDING) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order is already placed or cancelled");
        }

        Address shippingAddress = addressRepository.findById(shippingAddressId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Shipping address not found"));

        order.setShippingAddress(shippingAddress);
        order.setStatus(OrderStatus.CONFIRMED);
        // Here you would typically set the shipping address and other details

        return orderRepository.save(order);
    }

    @Transactional
    public Order removeItemFromOrder(UUID orderId, UUID productId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        OrderItem itemToRemove = order.getOrderItems().stream()
                .filter(item -> item.getProduct().getId().equals(productId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item not found in order"));

        order.getOrderItems().remove(itemToRemove);
        orderItemRepository.delete(itemToRemove);

        recalculateOrderTotal(order);
        return orderRepository.save(order);
    }

    @Transactional
    public Order cancelOrder(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Order is already cancelled");
        }

        if (order.getStatus() == OrderStatus.CONFIRMED || order.getStatus() == OrderStatus.SHIPPED
                || order.getStatus() == OrderStatus.DELIVERED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Confirmed orders cannot be cancelled");
        }

        order.setStatus(OrderStatus.CANCELLED);
        return orderRepository.save(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderDto.OrderResponse> getAllOrders(Pageable pageable) {
        UUID customerId = getUserId();
        Page<Order> orders = orderRepository.findByCustomerId(customerId, pageable);
        return orders.map(this::toOrderResponse);
    }

    @Transactional(readOnly = true)
    public OrderDto.OrderResponse getOrder(UUID orderId) {
        UUID customerId = getUserId();
        return orderRepository.findByIdAndCustomerId(orderId, customerId).stream()
                .map(this::toOrderResponse)
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    // --- Helpers ---

    private Order createNewOrder(UUID customerId) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));

        Order newOrder = new Order();
        newOrder.setCustomer(customer);
        newOrder.setStatus(OrderStatus.PENDING);
        newOrder.setOrderNumber("ORD-" + UUID.randomUUID().toString());
        newOrder.setTotalAmount(BigDecimal.ZERO);
        return newOrder;
    }

    private void recalculateOrderTotal(Order order) {
        List<OrderItem> items = order.getOrderItems() == null ? List.of() : order.getOrderItems();

        BigDecimal total = items.stream()
                .map(item -> {
                    BigDecimal price = item.getPrice() == null ? BigDecimal.ZERO : item.getPrice();
                    Integer quantityObj = item.getQuantity();
                    long quantity = quantityObj == null ? 0L : quantityObj.longValue();
                    return price.multiply(BigDecimal.valueOf(quantity));
                })
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        order.setTotalAmount(total);
    }

    private OrderDto.OrderResponse toOrderResponse(Order order) {
        List<OrderDto.OrderItemResponse> items = order.getOrderItems() == null
                ? List.of()
                : order.getOrderItems().stream()
                        .map(item -> {
                            BigDecimal price = item.getPrice() == null ? BigDecimal.ZERO : item.getPrice();
                            Integer quantityObj = item.getQuantity();
                            int quantity = quantityObj == null ? 0 : quantityObj;
                            BigDecimal subtotal = price.multiply(BigDecimal.valueOf(quantity));

                            UUID productId = item.getProduct() == null ? null : item.getProduct().getId();
                            String productName = item.getProduct() == null ? null : item.getProduct().getTitle();

                            return new OrderDto.OrderItemResponse(
                                    productId,
                                    productName,
                                    quantity,
                                    price,
                                    subtotal);
                        })
                        .toList();

        return new OrderDto.OrderResponse(
                order.getId(),
                order.getOrderNumber(),
                order.getStatus() == null ? null : order.getStatus().name(),
                order.getTotalAmount(),
                items);
    }

}
