
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.CouponUsageRequestDTO;
import com.homebite.backend.dto.CouponUsageResponseDTO;
import com.homebite.backend.entity.Coupon;
import com.homebite.backend.entity.CouponUsage;
import com.homebite.backend.entity.Order;
import com.homebite.backend.repository.CouponRepository;
import com.homebite.backend.repository.CouponUsageRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class CouponUsageService {

    private final CouponUsageRepository couponUsageRepository;
    private final CouponRepository couponRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;

    public CouponUsageService(
            CouponUsageRepository couponUsageRepository,
            CouponRepository couponRepository,
            UserRepository userRepository,
            OrderRepository orderRepository) {

        this.couponUsageRepository = couponUsageRepository;
        this.couponRepository = couponRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
    }

    private CouponUsageResponseDTO convertToDTO(CouponUsage usage) {

        CouponUsageResponseDTO dto = new CouponUsageResponseDTO();

        dto.setId(usage.getId());
        dto.setCouponId(usage.getCouponId());
        dto.setUserId(usage.getUserId());
        dto.setOrderId(usage.getOrderId());
        dto.setDiscountApplied(usage.getDiscountApplied());
        dto.setUsedAt(usage.getUsedAt());

        return dto;
    }

    @Transactional
    public CouponUsageResponseDTO recordCouponUsage(CouponUsageRequestDTO request) {

        Coupon coupon = couponRepository.findById(request.getCouponId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon not found"));

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order does not belong to this user");
        }

        if (!Boolean.TRUE.equals(coupon.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon is inactive");
        }

        LocalDateTime now = LocalDateTime.now();

        if (now.isBefore(coupon.getValidFrom())
                || now.isAfter(coupon.getValidUntil())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon is outside its validity period");
        }

        if (coupon.getUsageLimit() != null
                && coupon.getUsageCount() >= coupon.getUsageLimit()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Coupon usage limit reached");
        }

        if (order.getItemTotal().compareTo(coupon.getMinimumOrderAmount()) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order does not meet the coupon minimum amount");
        }

        if (request.getDiscountApplied().compareTo(order.getItemTotal()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Discount cannot exceed the order item total");
        }

        if (!couponUsageRepository.findByOrderId(request.getOrderId()).isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Coupon usage is already recorded for this order");
        }

        CouponUsage usage = new CouponUsage();

        usage.setCouponId(request.getCouponId());
        usage.setUserId(request.getUserId());
        usage.setOrderId(request.getOrderId());
        usage.setDiscountApplied(request.getDiscountApplied());

        CouponUsage savedUsage = couponUsageRepository.save(usage);

        coupon.setUsageCount(coupon.getUsageCount() + 1);
        couponRepository.save(coupon);

        return convertToDTO(savedUsage);
    }

    public List<CouponUsageResponseDTO> getAllCouponUsages() {

        return couponUsageRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CouponUsageResponseDTO getCouponUsageById(Long id) {

        CouponUsage usage = couponUsageRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Coupon usage not found"));

        return convertToDTO(usage);
    }

    public List<CouponUsageResponseDTO> getUsagesByCoupon(Long couponId) {

        return couponUsageRepository.findByCouponId(couponId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CouponUsageResponseDTO> getUsagesByUser(Long userId) {

        return couponUsageRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CouponUsageResponseDTO> getUsagesByOrder(Long orderId) {

        return couponUsageRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
