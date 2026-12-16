
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.ReviewRequestDTO;
import com.homebite.backend.dto.ReviewResponseDTO;
import com.homebite.backend.service.ReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    private final ReviewService reviewService;

    public ReviewController(ReviewService reviewService) {
        this.reviewService = reviewService;
    }

    @PostMapping
    public ResponseEntity<ReviewResponseDTO> createReview(
            @Valid @RequestBody ReviewRequestDTO request) {

        return new ResponseEntity<>(
                reviewService.createReview(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ReviewResponseDTO>> getAllReviews() {
        return ResponseEntity.ok(reviewService.getAllReviews());
    }

    @GetMapping("/visible")
    public ResponseEntity<List<ReviewResponseDTO>> getVisibleReviews() {
        return ResponseEntity.ok(reviewService.getVisibleReviews());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> getReviewById(
            @PathVariable Long id) {

        return ResponseEntity.ok(reviewService.getReviewById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(reviewService.getReviewsByUser(userId));
    }

    @GetMapping("/dish/{dishId}")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByDish(
            @PathVariable Long dishId) {

        return ResponseEntity.ok(reviewService.getReviewsByDish(dishId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ReviewResponseDTO>> getReviewsByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(reviewService.getReviewsByOrder(orderId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponseDTO> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewRequestDTO request) {

        return ResponseEntity.ok(
                reviewService.updateReview(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> hideReview(@PathVariable Long id) {

        reviewService.hideReview(id);
        return ResponseEntity.noContent().build();
    }
}
