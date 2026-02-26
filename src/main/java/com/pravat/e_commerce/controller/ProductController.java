package com.pravat.e_commerce.controller;

import java.math.BigDecimal;
import java.util.UUID;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.ProductDto;
import com.pravat.e_commerce.service.ProductService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    @GetMapping("/search")
    public ResponseEntity<Page<ProductDto.GetProductDto>> searchProducts( @RequestParam(required = false) String query,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice,
            @RequestParam(required = false) Boolean active,
            Pageable pageable) {
        try {
            Page<ProductDto.GetProductDto> products = productService.filterProducts(query, category, minPrice, maxPrice, active, pageable);
            if (products.hasContent()) {
                return ResponseEntity.ok(products);
            }
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No products found matching the query");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to search products");
        }
    }

    @GetMapping("/get-all-for-seller")
    public ResponseEntity<Page<ProductDto.GetProductDto>> getAllProductsForSeller(Pageable pageable) {
        try {
            Page<ProductDto.GetProductDto> products = productService.getAllProductsForSeller(pageable);
            return ResponseEntity.ok(products);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch products");
        }
    }

    @GetMapping("/get-by-id")
    public ResponseEntity<ProductDto.GetProductDto> getProductById(@RequestParam("id") String id) {
        try {
            ProductDto.GetProductDto product = productService.getProductById(UUID.fromString(id));
            return ResponseEntity.ok(product);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to fetch product");
        }
    }

    @PostMapping("/add")
    public ResponseEntity<ProductDto.GetProductDto> addProduct(@Valid @RequestBody ProductDto.ProductSummaryDto product) {
        try {
            ProductDto.GetProductDto savedProduct = productService.addProduct(product);
            return ResponseEntity.ok(savedProduct);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to add product");
        }
    }

    @PutMapping("/update")
    public ResponseEntity<ProductDto.GetProductDto> updateProduct(@RequestParam("id") String id,
            @Valid @RequestBody ProductDto.ProductSummaryDto productRequest) {
        try {
            ProductDto.GetProductDto updatedProduct = productService.updateProduct(productRequest, UUID.fromString(id));
            return ResponseEntity.ok(updatedProduct);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to update product");
        }
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteProduct(@RequestParam("id") String id) {
        try {
            productService.deleteProduct(UUID.fromString(id));
            return ResponseEntity.ok("Product deleted successfully");
        } catch (ResponseStatusException e) {
            throw e;
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid product id");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Failed to delete product");
        }
    }
}
