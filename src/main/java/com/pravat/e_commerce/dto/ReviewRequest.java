package com.pravat.e_commerce.dto;

import java.util.UUID;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {
   
    public record CreateReviewRequest(
        @NotBlank(message = "Comment cannot be blank")
        String comment,
        
        @NotNull(message = "Rating cannot be null")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        Integer rating,
        
        @NotNull(message = "Product ID cannot be null")
        UUID productId
    ) {}

    public record UpdateReviewRequest(
        @NotNull(message = "Review ID cannot be null")
        UUID reviewId,
        
        @NotBlank(message = "Comment cannot be blank")
        String comment,
        
        @NotNull(message = "Rating cannot be null")
        @Min(value = 1, message = "Rating must be at least 1")
        @Max(value = 5, message = "Rating must be at most 5")
        Integer rating
    ) {}

    public record ReviewResponse(
        UUID id,
        String comment,
        Integer rating,
        UUID userId,
        UUID productId
    ) {}
}
