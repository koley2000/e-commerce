package com.pravat.e_commerce.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pravat.e_commerce.model.Cart;

@Repository
public interface CartRepository extends JpaRepository<Cart, UUID> {
    Cart findByCustomerId(UUID customerId); 

    List<Cart> findByIdAndCustomerId(UUID id, UUID customerId);
}
