package com.pravat.e_commerce.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pravat.e_commerce.enums.OrderStatus;
import com.pravat.e_commerce.model.Order;

@Repository
public interface OrderRepository extends JpaRepository<Order, UUID> {
    Optional<Order> findByOrderNumber(String orderNumber);

    Page<Order> findByCustomerId(UUID customerId, Pageable pageable);

    List<Order> findByCustomerId(UUID customerId);

    List<Order> findByStatus(OrderStatus status);

    List<Order> findFirstByCustomerIdAndStatus(UUID customerId, OrderStatus status);

    List<Order> findByIdAndCustomerId(UUID id, UUID customerId);
}
