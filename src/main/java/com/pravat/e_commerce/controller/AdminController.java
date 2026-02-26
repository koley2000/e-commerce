package com.pravat.e_commerce.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.AdminDto;
import com.pravat.e_commerce.dto.ProductDto;
import com.pravat.e_commerce.dto.UserDto;
import com.pravat.e_commerce.enums.ProductStatus;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.service.AdminService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    // ======================= USER MANAGEMENT =======================

    /**
     * Get all users
     * GET /api/admin/users
     */
    @GetMapping("/users")
    public ResponseEntity<List<UserDto>> getAllUsers() {
        try {
            List<UserDto> users = adminService.getAllUsers();
            return ResponseEntity.ok(users);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch users");
        }
    }

    /**
     * Get users by role
     * GET /api/admin/users/role/{role}
     */
    @GetMapping("/users/role/{role}")
    public ResponseEntity<List<UserDto>> getUsersByRole(@PathVariable String role) {
        try {
            Role enumRole = Role.valueOf(role.toUpperCase());
            List<UserDto> users = adminService.getUsersByRole(enumRole);
            return ResponseEntity.ok(users);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch users");
        }
    }

    /**
     * Get user by ID
     * GET /api/admin/users/{userId}
     */
    @GetMapping("/users/{userId}")
    public ResponseEntity<UserDto> getUserById(@PathVariable UUID userId) {
        try {
            UserDto user = adminService.getUserById(userId);
            return ResponseEntity.ok(user);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch user");
        }
    }

    /**
     * Change user role
     * PUT /api/admin/users/{userId}/role
     */
    @PutMapping("/users/{userId}/role")
    public ResponseEntity<UserDto> changeUserRole(@PathVariable UUID userId, @RequestBody Role request) {
        try {
            if (request == null) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role is required");
            }
            UserDto updatedUser = adminService.changeUserRole(userId, request);
            return ResponseEntity.ok(updatedUser);
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid role");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update user role");
        }
    }

    /**
     * Suspend a user
     * DELETE /api/admin/users/{userId}
     */
    @PutMapping("/users/{userId}")
    public ResponseEntity<Void> suspendUser(@PathVariable UUID userId) {
        try {
            adminService.suspendUser(userId);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to suspend user");
        }
    }

    // ======================= PRODUCT MANAGEMENT =======================

    /**
     * Get all products
     * GET /api/admin/products
     */
    @GetMapping("/products")
    public ResponseEntity<List<ProductDto.GetProductDto>> getAllProducts() {
        try {
            List<ProductDto.GetProductDto> products = adminService.getAllProducts();
            return ResponseEntity.ok(products);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch products");
        }
    }

    /**
     * Get pending products
     * GET /api/admin/products/pending
     */
    @GetMapping("/products/pending")
    public ResponseEntity<List<ProductDto.GetProductDto>> getPendingProducts() {
        try {
            List<ProductDto.GetProductDto> products = adminService.getPendingProducts();
            return ResponseEntity.ok(products);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch pending products");
        }
    }


    /**
     * Update product status
     * PUT /api/admin/products/{productId}
     */
    @PutMapping("/products/{productId}")
    public ResponseEntity<ProductDto.GetProductDto> updateProductStatus(@PathVariable UUID productId, @RequestBody ProductStatus newStatus) {
        try {
            ProductDto.GetProductDto product = adminService.updateProductStatus(productId, newStatus);
            return ResponseEntity.ok(product);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update product status");
        }
    }

    /**
     * Delete a product
     * DELETE /api/admin/products/{productId}
     */
    @DeleteMapping("/products/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable UUID productId) {
        try {
            adminService.deleteProduct(productId);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete product");
        }
    }

    // ======================= ORDER MANAGEMENT =======================

    /**
     * Get all orders
     * GET /api/admin/orders
     */
    @GetMapping("/orders")
    public ResponseEntity<List<Order>> getAllOrders() {
        try {
            List<Order> orders = adminService.getAllOrders();
            return ResponseEntity.ok(orders);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch orders");
        }
    }

    /**
     * Get order by ID
     * GET /api/admin/orders/{orderId}
     */
    @GetMapping("/orders/{orderId}")
    public ResponseEntity<Order> getOrderById(@PathVariable UUID orderId) {
        try {
            Order order = adminService.getOrderById(orderId);
            return ResponseEntity.ok(order);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch order");
        }
    }

    // ======================= DASHBOARD =======================

    /**
     * Get admin dashboard statistics
     * GET /api/admin/dashboard/stats
     */
    @GetMapping("/dashboard/stats")
    public ResponseEntity<AdminDto> getDashboardStats() {
        try {
            AdminDto stats = adminService.getDashboardStats();
            return ResponseEntity.ok(stats);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch dashboard stats");
        }
    }
}
