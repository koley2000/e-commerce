package com.pravat.e_commerce.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.CategoryDto;
import com.pravat.e_commerce.enums.Role;
import com.pravat.e_commerce.model.Category;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.CategoryRepository;
import com.pravat.e_commerce.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CategoryService {
  
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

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

    @Transactional
    public CategoryDto createCategory(CategoryDto categoryDto) {
        UUID userId = getUserId();
        if (userRepository.findById(userId).get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        Category category = new Category();
        category.setName(categoryDto.getName());
        categoryRepository.save(category);
        return categoryDto;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> getAllCategory() {
        List<Category> categories = categoryRepository.findAll();
        return categories.stream()
                .map(cat -> {
                    CategoryDto dto = new CategoryDto();
                    dto.setName(cat.getName());
                    return dto;
                })
                .toList();
    }

    @Transactional
    public CategoryDto updateCategory(CategoryDto categoryDto) {
        UUID userId = getUserId();
        if (userRepository.findById(userId).get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        Category category = categoryRepository.findByName(categoryDto.getName())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        category.setName(categoryDto.getName());
        categoryRepository.save(category);
        return categoryDto;
    }

    @Transactional
    public CategoryDto deleteCategory(UUID categoryId) {
        UUID userId = getUserId();
        if (userRepository.findById(userId).get().getRole() != Role.ADMIN) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }

        Category category = categoryRepository.findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Category not found"));
        categoryRepository.delete(category);
        CategoryDto dto = new CategoryDto();
        dto.setName(category.getName());
        return dto;
    }
}
