package com.pravat.e_commerce.repository;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.pravat.e_commerce.enums.OrderStatus;
import com.pravat.e_commerce.model.OrderItem;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
     List<OrderItem> findByOrderId(UUID orderId);

     @Query("SELECT oi FROM OrderItem oi WHERE oi.product.seller.id = :sellerId")
     List<OrderItem> findByProductSellerId(@Param("sellerId") UUID sellerId);

     @Query("SELECT oi FROM OrderItem oi WHERE oi.product.seller.id = :sellerId AND oi.id = :orderItemId")
     List<OrderItem> findByProductSellerIdAndOrderItemId(@Param("sellerId") UUID sellerId, @Param("orderItemId") UUID orderItemId);

     @Query("SELECT oi FROM OrderItem oi WHERE oi.product.seller.id = :sellerId AND oi.order.status IN :statuses")
     List<OrderItem> findByProductSellerIdAndOrderStatusIn(@Param("sellerId") UUID sellerId, @Param("statuses") List<OrderStatus> statuses);
}
