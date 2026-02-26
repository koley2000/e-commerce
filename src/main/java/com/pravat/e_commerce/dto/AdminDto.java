package com.pravat.e_commerce.dto;

import lombok.Data;

@Data
public class AdminDto {
    
    private long totalUsers;
    private long totalCustomers;
    private long totalSellers;
    private long totalProducts;
    private long activeProducts;
    private long pendingProducts;
    private long totalOrders;

}
