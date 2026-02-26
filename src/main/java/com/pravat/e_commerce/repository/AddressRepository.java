package com.pravat.e_commerce.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.pravat.e_commerce.model.Address;

@Repository
public interface AddressRepository extends JpaRepository<Address,UUID> {

    List<Address> findByUserId(UUID userId);
    Address findByIdAndUserId(UUID id, UUID userId);
}
