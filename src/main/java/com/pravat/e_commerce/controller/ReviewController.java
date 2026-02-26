package com.pravat.e_commerce.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import jakarta.validation.Valid;

import com.pravat.e_commerce.dto.ReviewRequest;
import com.pravat.e_commerce.service.ReviewService;

import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/get-review-by-product")
    public ResponseEntity<List<ReviewRequest.ReviewResponse>> getReviewByProduct(@RequestParam("id") UUID productId) {
        try {
            List<ReviewRequest.ReviewResponse> reviews = reviewService.getReviewByProduct(productId);
            return ResponseEntity.ok(reviews);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }

    }

    @GetMapping("/get-average-review-by-product")
    public ResponseEntity<Double> getAverageReviewByProduct(@RequestParam("id") UUID productId) {
        try {
            Double average = reviewService.getAverageRating(productId);
            return ResponseEntity.ok(average);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }
    }

    @PostMapping("/add-review")
    public ResponseEntity<ReviewRequest.ReviewResponse> addReview(@Valid @RequestBody ReviewRequest.CreateReviewRequest request) {
        try {
            ReviewRequest.ReviewResponse response = reviewService.createReview(request);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }
    }

    @PutMapping("/update-review")
    public ResponseEntity<ReviewRequest.ReviewResponse> updateReview(@Valid @RequestBody ReviewRequest.UpdateReviewRequest request) {
        try {
            ReviewRequest.ReviewResponse response = reviewService.updateReview(request);
            return ResponseEntity.ok(response);
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }
    }

    @DeleteMapping("/delete-review")
    public ResponseEntity<Void> deleteReview(@RequestParam("id") UUID reviewId) {
        try {
            reviewService.deleteReview(reviewId);
            return ResponseEntity.noContent().build();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw e;
        }
    }

}
