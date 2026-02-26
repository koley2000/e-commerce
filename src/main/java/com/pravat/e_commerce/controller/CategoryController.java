package com.pravat.e_commerce.controller;

import java.util.List;
import java.util.UUID;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.pravat.e_commerce.dto.CategoryDto;
import com.pravat.e_commerce.service.CategoryService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {

    private final CategoryService categoryService;
    
    @GetMapping("/get-all")
    public List<CategoryDto> getAllCategories() {
        try {
            return categoryService.getAllCategory();
        } catch (Exception e) {
           throw new RuntimeException("Failed to fetch categories");
        }
    }

    @PostMapping("/create")
    public CategoryDto createCategory(@Valid @RequestBody CategoryDto categoryDto) {
        try {
            return categoryService.createCategory(categoryDto);
        } catch (Exception e) {
           throw new RuntimeException("Failed to create category");
        }
    }

    @PutMapping("/update")
    public CategoryDto updateCategory(@Valid @RequestBody CategoryDto categoryDto) {
        try {
            return categoryService.updateCategory(categoryDto);
        } catch (Exception e) {
           throw new RuntimeException("Failed to update category");
        }
    }

    @DeleteMapping("/delete")
    public CategoryDto deleteCategory(@RequestParam("id") UUID categoryId) {
        try {
            return categoryService.deleteCategory(categoryId);
        } catch (Exception e) {
           throw new RuntimeException("Failed to delete category");
        }
    }
}
