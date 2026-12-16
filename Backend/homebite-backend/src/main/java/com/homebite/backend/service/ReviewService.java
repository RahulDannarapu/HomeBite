
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.ReviewRequestDTO;
import com.homebite.backend.dto.ReviewResponseDTO;
import com.homebite.backend.entity.Review;
import com.homebite.backend.repository.DishRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.ReviewRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final DishRepository dishRepository;
    private final OrderRepository orderRepository;

    public ReviewService(
            ReviewRepository reviewRepository,
            UserRepository userRepository,
            DishRepository dishRepository,
            OrderRepository orderRepository) {
        this.reviewRepository = reviewRepository;
        this.userRepository = userRepository;
        this.dishRepository = dishRepository;
        this.orderRepository = orderRepository;
    }

    private ReviewResponseDTO convertToDTO(Review review) {
        ReviewResponseDTO dto = new ReviewResponseDTO();

        dto.setId(review.getId());
        dto.setUserId(review.getUserId());
        dto.setDishId(review.getDishId());
        dto.setOrderId(review.getOrderId());
        dto.setRating(review.getRating());
        dto.setReviewComment(review.getReviewComment());
        dto.setIsVisible(review.getIsVisible());
        dto.setCreatedAt(review.getCreatedAt());
        dto.setUpdatedAt(review.getUpdatedAt());

        return dto;
    }

    @Transactional
    public ReviewResponseDTO createReview(ReviewRequestDTO request) {

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        if (!dishRepository.existsById(request.getDishId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Dish not found");
        }

        if (!orderRepository.existsById(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found");
        }

        if (reviewRepository.existsByUserIdAndDishIdAndOrderId(
                request.getUserId(),
                request.getDishId(),
                request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Review already exists");
        }

        Review review = new Review();

        review.setUserId(request.getUserId());
        review.setDishId(request.getDishId());
        review.setOrderId(request.getOrderId());
        review.setRating(request.getRating());
        review.setReviewComment(request.getReviewComment());
        review.setIsVisible(true);

        return convertToDTO(reviewRepository.save(review));
    }

    public List<ReviewResponseDTO> getAllReviews() {
        return reviewRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewResponseDTO> getVisibleReviews() {
        return reviewRepository.findByIsVisibleTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ReviewResponseDTO getReviewById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        return convertToDTO(review);
    }

    public List<ReviewResponseDTO> getReviewsByUser(Long userId) {
        return reviewRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewResponseDTO> getReviewsByDish(Long dishId) {
        return reviewRepository.findByDishId(dishId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ReviewResponseDTO> getReviewsByOrder(Long orderId) {
        return reviewRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ReviewResponseDTO updateReview(Long id, ReviewRequestDTO request) {

        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        if (!userRepository.existsById(request.getUserId())
                || !dishRepository.existsById(request.getDishId())
                || !orderRepository.existsById(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User, dish or order not found");
        }

        review.setUserId(request.getUserId());
        review.setDishId(request.getDishId());
        review.setOrderId(request.getOrderId());
        review.setRating(request.getRating());
        review.setReviewComment(request.getReviewComment());

        return convertToDTO(reviewRepository.save(review));
    }

    @Transactional
    public void hideReview(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Review not found"));

        review.setIsVisible(false);
        reviewRepository.save(review);
    }
}
