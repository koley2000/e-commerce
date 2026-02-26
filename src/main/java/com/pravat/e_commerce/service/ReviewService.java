package com.pravat.e_commerce.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.pravat.e_commerce.dto.ReviewRequest;
import com.pravat.e_commerce.model.Product;
import com.pravat.e_commerce.model.Review;
import com.pravat.e_commerce.model.User;
import com.pravat.e_commerce.repository.ProductRepository;
import com.pravat.e_commerce.repository.ReviewRepository;
import com.pravat.e_commerce.repository.UserRepository;

import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;



@Service
@RequiredArgsConstructor
public class ReviewService {

    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;

    private User getUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication == null
                    || !authentication.isAuthenticated()
                    || authentication instanceof AnonymousAuthenticationToken) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated");
        }
        String email = authentication.getName();
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not authenticated"));
        return user;
    }

    @Transactional(readOnly = true)
    public List<ReviewRequest.ReviewResponse> getReviewByProduct(UUID productId) {
        List<Review> review = reviewRepository.findByProductId(productId);

        if((review == null) || (review.size() == 0)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found");
        }   
        
        return review.stream().map(r -> new ReviewRequest.ReviewResponse(
            r.getId(),
            r.getComment(),
            r.getRating(),
            r.getUser().getId(),
            r.getProduct().getId()
        )).toList();
    }

    @Transactional
    public ReviewRequest.ReviewResponse createReview(ReviewRequest.CreateReviewRequest request) {
        Product product = productRepository.findById(request.productId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Product not found"));

        Review review = new Review();
        review.setComment(request.comment());
        review.setRating(request.rating());
        review.setProduct(product);
        review.setUser(getUser());

        Review savedReview = reviewRepository.save(review);
        
        return new ReviewRequest.ReviewResponse(
            savedReview.getId(),
            savedReview.getComment(),
            savedReview.getRating(),
            savedReview.getUser().getId(),
            savedReview.getProduct().getId()
        );
    }

    @Transactional
    public ReviewRequest.ReviewResponse updateReview(ReviewRequest.UpdateReviewRequest request) {
        Review review = reviewRepository.findById(request.reviewId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));

        User currentUser = getUser();
        if (!review.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to update this review");
        }

        review.setComment(request.comment());
        review.setRating(request.rating());

        Review updatedReview = reviewRepository.save(review);

        return new ReviewRequest.ReviewResponse(
            updatedReview.getId(),
            updatedReview.getComment(),
            updatedReview.getRating(),
            updatedReview.getUser().getId(),
            updatedReview.getProduct().getId()
        );
    }

    @Transactional
    public void deleteReview(UUID reviewId) {
        Review review = reviewRepository.findById(reviewId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review not found"));

        User currentUser = getUser();
        if (!review.getUser().getId().equals(currentUser.getId())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not allowed to delete this review");
        }

        reviewRepository.delete(review);
    }
    
    @Transactional(readOnly = true)
    public Double getAverageRating(UUID productId) {
        Double averageRating = reviewRepository.getAverageRating(productId);
        if (averageRating == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No reviews found for the product");
        }
        return averageRating;
    }
}
