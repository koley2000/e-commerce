package com.pravat.e_commerce.repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.pravat.e_commerce.model.Category;
import com.pravat.e_commerce.model.Product;

public interface ProductRepository extends JpaRepository<Product, UUID> {

    List<Product> findBySellerId(UUID sellerId);

    Page<Product> findBySellerIdAndActive(UUID sellerId, Boolean active, Pageable pageable);

    Product findByIdAndSellerId(UUID id, UUID sellerId);

    List<Product> findByStatus(String status);

    Boolean existsByIdAndSellerId(UUID id, UUID sellerId);

    Long deleteByIdAndSellerId(UUID id, UUID sellerId);

    // Combined search + filter
    @Query("""
                SELECT p FROM Product p
                WHERE (:query IS NULL OR
                      LOWER(p.title) LIKE LOWER(CONCAT('%', :query, '%')))
                  AND (:category IS NULL OR p.category = :category)
                  AND (:minPrice IS NULL OR p.price >= :minPrice)
                  AND (:maxPrice IS NULL OR p.price <= :maxPrice)
                  AND (:active IS NULL OR p.active = :active)
            """)
    Page<Product> searchAndFilter(
            @Param("query") String query,
            @Param("category") Category category,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            @Param("active") Boolean active,
            Pageable pageable);
}
