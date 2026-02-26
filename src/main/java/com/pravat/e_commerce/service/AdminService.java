package com.pravat.e_commerce.service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.AdminDto;
import com.pravat.e_commerce.dto.ProductDto;
import com.pravat.e_commerce.dto.UserDto;
import com.pravat.e_commerce.enums.ProductStatus;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.Order;
import com.pravat.e_commerce.model.Product;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.OrderRepository;
import com.pravat.e_commerce.repository.ProductRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminService {

    private final UserRepository userRepository;
    private final ProductRepository productRepository;
    private final OrderRepository orderRepository;

    /**
     * Verify that the authenticated user is an ADMIN
     */
    private void verifyAdminRole() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));

        if (user.getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
        }
    }

    /**
     * Get all users
     */
    @Transactional(readOnly = true)
    public List<UserDto> getAllUsers() {
        verifyAdminRole();
        return userRepository.findAll().stream()
                .map(this::convertToUserDto)
                .collect(Collectors.toList());
    }

    /**
     * Get all users by role
     */
    @Transactional(readOnly = true)
    public List<UserDto> getUsersByRole(Role role) {
        verifyAdminRole();
        return userRepository.findAll().stream()
                .filter(user -> user.getRole() == role)
                .map(this::convertToUserDto)
                .collect(Collectors.toList());
    }

    /**
     * Get user by ID
     */
    @Transactional(readOnly = true)
    public UserDto getUserById(UUID userId) {
        verifyAdminRole();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        return convertToUserDto(user);
    }

    /**
     * Change user role
     */
    @Transactional
    public UserDto changeUserRole(UUID userId, Role newRole) {
        verifyAdminRole();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setRole(newRole);
        return convertToUserDto(userRepository.save(user));
    }

    /**
     * Delete a user
     */
    @Transactional
    public void suspendUser(UUID userId) {
        verifyAdminRole();
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
        user.setIsActive(false);
        userRepository.save(user);
    }

    /**
     * Get all products
     */
    @Transactional(readOnly = true)
    public List<ProductDto.GetProductDto> getAllProducts() {
        verifyAdminRole();
        return productRepository.findAll().stream()
                .map(this::convertToProductDto)
                .collect(Collectors.toList());
    }

    /**
     * Get all pending/unapproved products
     */
    @Transactional(readOnly = true)
    public List<ProductDto.GetProductDto> getPendingProducts() {
        verifyAdminRole();
        return productRepository.findAll().stream()
                .filter(product -> !product.isActive())
                .map(this::convertToProductDto)
                .collect(Collectors.toList());
    }

    /**
     * Update a product status (approve/activate or reject/deactivate)
     */
    @Transactional
    public ProductDto.GetProductDto updateProductStatus(UUID productId, ProductStatus newStatus) {
        verifyAdminRole();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        product.setActive(true);
        product.setStatus(newStatus);
        return convertToProductDto(productRepository.save(product));
    }

    /**
     * Delete a product
     */
    @Transactional
    public void deleteProduct(UUID productId) {
        verifyAdminRole();
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));
        productRepository.delete(product);
    }

    /**
     * Get all orders
     */
    @Transactional(readOnly = true)
    public List<Order> getAllOrders() {
        verifyAdminRole();
        return orderRepository.findAll();
    }

    /**
     * Get order by ID
     */
    @Transactional(readOnly = true)
    public Order getOrderById(UUID orderId) {
        verifyAdminRole();
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Order not found"));
    }

    /**
     * Get admin dashboard statistics
     */
    @Transactional(readOnly = true)
    public AdminDto getDashboardStats() {
        verifyAdminRole();

        long totalUsers = userRepository.count();
        long totalCustomers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.CUSTOMER).count();
        long totalSellers = userRepository.findAll().stream()
                .filter(u -> u.getRole() == Role.SELLER).count();

        long totalProducts = productRepository.count();
        long activeProducts = productRepository.findAll().stream()
                .filter(Product::isActive).count();
        long pendingProducts = totalProducts - activeProducts;

        long totalOrders = orderRepository.count();

        AdminDto dto = new AdminDto();
        dto.setTotalUsers(totalUsers);
        dto.setTotalCustomers(totalCustomers);
        dto.setTotalSellers(totalSellers);
        dto.setTotalProducts(totalProducts);
        dto.setActiveProducts(activeProducts);
        dto.setPendingProducts(pendingProducts);
        dto.setTotalOrders(totalOrders);
        return dto;
    }

    // Helper methods

    private UserDto convertToUserDto(User user) {
        UserDto dto = new UserDto();
        dto.setEmail(user.getEmail());
        dto.setName(user.getName());
        dto.setPhone(user.getPhone());
        dto.setRole(user.getRole());
        return dto;
    }

    private ProductDto.GetProductDto convertToProductDto(Product product) {
        ProductDto.GetProductDto dto = new ProductDto.GetProductDto(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getPrice(),
                product.getInventoryCount(),
                product.getImageUrl(),
                product.getStatus(),
                product.isActive());
        return dto;
    }
}
