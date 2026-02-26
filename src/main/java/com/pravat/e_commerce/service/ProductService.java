package com.pravat.e_commerce.service;

import java.math.BigDecimal;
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

import com.pravat.e_commerce.dto.ProductDto;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.Category;
import com.pravat.e_commerce.model.Product;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.CategoryRepository;
import com.pravat.e_commerce.repository.ProductRepository;
import com.pravat.e_commerce.repository.UserRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final UserRepository userRepository;
    private final CategoryRepository categoryRepository;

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

    @Transactional(readOnly = true)
    public Page<ProductDto.GetProductDto> getAllProductsForSeller(Pageable pageable) {
        Page<Product> products = productRepository.findBySellerIdAndActive(getUserId(), true, pageable);
        return products.map(this::toProductDto);
    }

    @Transactional(readOnly = true)
    public ProductDto.GetProductDto getProductById(UUID id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        User user = userRepository.findById(getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        boolean includeInventoryCount = false;
        if (user.getRole() == Role.SELLER && product.getSeller().getId().equals(user.getId())) {
            includeInventoryCount = true;
        }

        return toProductDto(product, includeInventoryCount);
    }

    @Transactional
    public ProductDto.GetProductDto addProduct(ProductDto.ProductSummaryDto productRequest) {
        User user = userRepository.findById(getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != Role.SELLER) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only sellers can add products");
        }

        Product product = new Product();
        product.setTitle(productRequest.title());
        product.setDescription(productRequest.description());
        product.setCategory(productRequest.category() != null ? categoryRepository.findByName(productRequest.category())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"))
                : null);
        product.setPrice(productRequest.price());
        product.setInventoryCount(productRequest.inventoryCount());
        product.setImageUrl(productRequest.imageUrl());
        product.setStatus(productRequest.status());
        product.setSeller(user);
        product.setActive(productRequest.active());

        Product savedProduct = productRepository.save(product);

        return toProductDto(savedProduct);
    }

    @Transactional
    public ProductDto.GetProductDto updateProduct(ProductDto.ProductSummaryDto productRequest, UUID id) {

        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        User user = userRepository.findById(getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        if (user.getRole() != Role.SELLER && !existingProduct.getSeller().getId().equals(user.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only sellers can update their own products");
        }

        existingProduct.setTitle(productRequest.title());
        existingProduct.setDescription(productRequest.description());
        existingProduct.setCategory(productRequest.category() != null
                ? categoryRepository.findByName(productRequest.category())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found"))
                : null);
        existingProduct.setPrice(productRequest.price());
        existingProduct.setInventoryCount(productRequest.inventoryCount());
        existingProduct.setImageUrl(productRequest.imageUrl());
        existingProduct.setActive(productRequest.active());
        existingProduct.setStatus(productRequest.status());

        Product updatedProduct = productRepository.save(existingProduct);
        return toProductDto(updatedProduct);
    }

    public Boolean deleteProduct(UUID id) {
        Product product = productRepository.findByIdAndSellerId(id, getUserId());
        if (product == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found");
        }

        productRepository.deleteByIdAndSellerId(id, getUserId());
        return true;
    }

    @Transactional(readOnly = true)
    public Page<ProductDto.GetProductDto> filterProducts(
            String query,
            String categoryName,
            BigDecimal minPrice,
            BigDecimal maxPrice,
            Boolean active,
            Pageable pageable) {
        Category category = categoryName != null ? categoryRepository.findByName(categoryName)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Category not found")) : null;
        Page<Product> products = productRepository.searchAndFilter(
                query, category, minPrice, maxPrice, active, pageable);
        return products.map(this::toProductDto);
    }

    // --- Helpers ---

    private ProductDto.GetProductDto toProductDto(Product product, boolean includeInventoryCount) {
        ProductDto.GetProductDto dto = new ProductDto.GetProductDto(
                product.getId(),
                product.getTitle(),
                product.getDescription(),
                product.getCategory() != null ? product.getCategory().getName() : null,
                product.getPrice(),
                includeInventoryCount ? product.getInventoryCount() : null,
                product.getImageUrl(),
                product.getStatus(),
                product.isActive());
        return dto;
    }

    private ProductDto.GetProductDto toProductDto(Product product) { // Convenience Overload
        return toProductDto(product, true);
    }
}