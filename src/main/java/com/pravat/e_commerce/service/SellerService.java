package com.pravat.e_commerce.service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.SellerOrderDto.AddressInfo;
import com.pravat.e_commerce.dto.SellerOrderDto.CustomerInfo;
import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderItemResponse;
import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderResponse;
import com.pravat.e_commerce.dto.SellerOrderDto.SellerOrderSummary;
import com.pravat.e_commerce.enums.OrderStatus;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.Address;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.model.OrderItem;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.OrderItemRepository;
import com.pravat.e_commerce.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class SellerService {

    private final OrderItemRepository orderItemRepository;
    private final UserRepository userRepository;

    /**
     * Gets the current authenticated seller's user ID.
     * Throws exception if user is not authenticated or not a seller.
     */
    private User getCurrentSeller() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        
        if (user.getRole() != Role.SELLER && user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Access denied. Seller role required.");
        }
        return user;
    }

    /**
     * Get all order items for the seller's products that need to be processed.
     * This includes orders with status PENDING and CONFIRMED.
     */
    @Transactional(readOnly = true)
    public List<SellerOrderItemResponse> getOrdersToProcess() {
        User seller = getCurrentSeller();
        List<OrderStatus> processingStatuses = Arrays.asList(OrderStatus.PENDING, OrderStatus.CONFIRMED);
        
        List<OrderItem> orderItems = orderItemRepository.findByProductSellerIdAndOrderStatusIn(
            seller.getId(), processingStatuses);
        
        return orderItems.stream()
                .map(this::mapToSellerOrderItemResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all order items for the seller's products filtered by a specific order ID.
     */
    @Transactional(readOnly = true)
    public List<SellerOrderResponse> getOrdersItemById(UUID orderItemId) {
        User seller = getCurrentSeller();
        
        List<OrderItem> orderItems = orderItemRepository.findByProductSellerIdAndOrderItemId(
            seller.getId(), orderItemId);
        
        return orderItems.stream()
                .map(this::mapToSellerOrderResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get all order items for the seller's products (all statuses).
     */
    @Transactional(readOnly = true)
    public List<SellerOrderItemResponse> getAllSellerOrders() {
        User seller = getCurrentSeller();
        
        List<OrderItem> orderItems = orderItemRepository.findByProductSellerId(seller.getId());
        
        return orderItems.stream()
                .map(this::mapToSellerOrderItemResponse)
                .collect(Collectors.toList());
    }

    /**
     * Get a summary of the seller's orders including counts and totals.
     */
    @Transactional(readOnly = true)
    public SellerOrderSummary getDashboard() {
        User seller = getCurrentSeller();
        
        List<OrderItem> allItems = orderItemRepository.findByProductSellerId(seller.getId());
        
        int pendingCount = 0;
        int confirmedCount = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        
        for (OrderItem item : allItems) {
            OrderStatus status = item.getOrder().getStatus();
            if (status == OrderStatus.PENDING) {
                pendingCount++;
            } else if (status == OrderStatus.CONFIRMED) {
                confirmedCount++;
            }
            
            // Calculate revenue from delivered orders
            if (status == OrderStatus.DELIVERED) {
                BigDecimal itemTotal = item.getPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                totalRevenue = totalRevenue.add(itemTotal);
            }
        }
        
        List<SellerOrderItemResponse> itemsToDisplay = allItems.stream()
                .map(this::mapToSellerOrderItemResponse)
                .collect(Collectors.toList());
        
        return new SellerOrderSummary(
            pendingCount,
            confirmedCount,
            pendingCount + confirmedCount,
            totalRevenue,
            itemsToDisplay
        );
    }

    @Transactional
    public List<SellerOrderItemResponse> processOrder(UUID orderItemId, OrderStatus newStatus) {
        User seller = getCurrentSeller();
        
        List<OrderItem> orderItems = orderItemRepository.findByProductSellerIdAndOrderItemId(
            seller.getId(), orderItemId);
        
        orderItems.forEach(item -> {
            item.getOrder().setStatus(newStatus);
            orderItemRepository.save(item);
        });
        
        return orderItems.stream()
                .map(this::mapToSellerOrderItemResponse)
                .collect(Collectors.toList());
    }

    public List<SellerOrderItemResponse> cancelOrder(UUID orderItemId) {
        return processOrder(orderItemId, OrderStatus.CANCELLED);
    }

    /**
     * Maps an OrderItem to SellerOrderItemResponse DTO.
     */
    private SellerOrderItemResponse mapToSellerOrderItemResponse(OrderItem orderItem) {
        Order order = orderItem.getOrder();
        
        BigDecimal subtotal = orderItem.getPrice().multiply(BigDecimal.valueOf(orderItem.getQuantity()));
        
        return new SellerOrderItemResponse(
            orderItem.getId(),
            order.getId(),
            order.getOrderNumber(),
            order.getStatus(),
            orderItem.getProduct().getId(),
            orderItem.getProduct().getTitle(),
            orderItem.getQuantity(),
            orderItem.getPrice(),
            subtotal
        );
    }

    private SellerOrderResponse mapToSellerOrderResponse(OrderItem orderItem) {
       
        Order order = orderItem.getOrder();
        SellerOrderItemResponse itemResponse = mapToSellerOrderItemResponse(orderItem);
        
        User customer = order.getCustomer();
        Address shippingAddress = order.getShippingAddress();
        
        CustomerInfo customerInfo = new CustomerInfo(
            customer.getId(),
            customer.getName(),
            customer.getEmail(),
            customer.getPhone()
        );
        
        AddressInfo addressInfo = null;
        if (shippingAddress != null) {
            addressInfo = new AddressInfo(
                shippingAddress.getStreet(),
                shippingAddress.getCity(),
                shippingAddress.getState(),
                shippingAddress.getZipCode(),
                shippingAddress.getCountry()
            );
        }
        
        return new SellerOrderResponse(List.of(itemResponse), customerInfo, addressInfo);
    }
}
