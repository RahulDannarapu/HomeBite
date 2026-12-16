
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.CouponRequestDTO;
import com.homebite.backend.dto.CouponResponseDTO;
import com.homebite.backend.entity.Coupon;
import com.homebite.backend.repository.CouponRepository;

@Service
public class CouponService {

    private final CouponRepository couponRepository;

    public CouponService(CouponRepository couponRepository) {
        this.couponRepository = couponRepository;
    }

    private CouponResponseDTO convertToDTO(Coupon coupon) {

        CouponResponseDTO dto = new CouponResponseDTO();

        dto.setId(coupon.getId());
        dto.setCouponCode(coupon.getCouponCode());
        dto.setDescription(coupon.getDescription());
        dto.setDiscountType(coupon.getDiscountType());
        dto.setDiscountValue(coupon.getDiscountValue());
        dto.setMinimumOrderAmount(coupon.getMinimumOrderAmount());
        dto.setMaximumDiscount(coupon.getMaximumDiscount());
        dto.setUsageLimit(coupon.getUsageLimit());
        dto.setUsageCount(coupon.getUsageCount());
        dto.setValidFrom(coupon.getValidFrom());
        dto.setValidUntil(coupon.getValidUntil());
        dto.setIsActive(coupon.getIsActive());
        dto.setCreatedAt(coupon.getCreatedAt());
        dto.setUpdatedAt(coupon.getUpdatedAt());

        return dto;
    }

    private void validateCouponDetails(CouponRequestDTO request) {

        if (request.getValidUntil().isBefore(request.getValidFrom())
                || request.getValidUntil().isEqual(request.getValidFrom())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Valid until must be after valid from");
        }

        if (request.getUsageLimit() != null && request.getUsageLimit() < 1) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Usage limit must be at least 1");
        }

        if (request.getDiscountType() == Coupon.DiscountType.PERCENTAGE
                && request.getDiscountValue().compareTo(new BigDecimal("100")) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Percentage discount cannot exceed 100");
        }

        if (request.getDiscountType() == Coupon.DiscountType.FIXED
                && request.getMaximumDiscount() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum discount is only applicable to percentage coupons");
        }
    }

    @Transactional
    public CouponResponseDTO addCoupon(CouponRequestDTO request) {

        String code = request.getCouponCode().trim().toUpperCase();

        if (couponRepository.existsByCouponCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Coupon code already exists");
        }

        validateCouponDetails(request);

        Coupon coupon = new Coupon();

        coupon.setCouponCode(code);
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount() == null
                        ? BigDecimal.ZERO
                        : request.getMinimumOrderAmount());
        coupon.setMaximumDiscount(request.getMaximumDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setUsageCount(0);
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidUntil(request.getValidUntil());
        coupon.setIsActive(
                request.getIsActive() == null ? true : request.getIsActive());

        Coupon savedCoupon = couponRepository.save(coupon);

        return convertToDTO(savedCoupon);
    }

    public List<CouponResponseDTO> getAllCoupons() {

        return couponRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<CouponResponseDTO> getActiveCoupons() {

        return couponRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CouponResponseDTO getCouponById(Long id) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Coupon not found"));

        return convertToDTO(coupon);
    }

    public CouponResponseDTO getCouponByCode(String code) {

        Coupon coupon = couponRepository.findByCouponCode(code.trim().toUpperCase())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Coupon not found"));

        return convertToDTO(coupon);
    }

    @Transactional
    public CouponResponseDTO updateCoupon(Long id, CouponRequestDTO request) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Coupon not found"));

        String code = request.getCouponCode().trim().toUpperCase();

        if (!coupon.getCouponCode().equals(code)
                && couponRepository.existsByCouponCode(code)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Coupon code already exists");
        }

        validateCouponDetails(request);

        coupon.setCouponCode(code);
        coupon.setDescription(request.getDescription());
        coupon.setDiscountType(request.getDiscountType());
        coupon.setDiscountValue(request.getDiscountValue());
        coupon.setMinimumOrderAmount(
                request.getMinimumOrderAmount() == null
                        ? BigDecimal.ZERO
                        : request.getMinimumOrderAmount());
        coupon.setMaximumDiscount(request.getMaximumDiscount());
        coupon.setUsageLimit(request.getUsageLimit());
        coupon.setValidFrom(request.getValidFrom());
        coupon.setValidUntil(request.getValidUntil());
        coupon.setIsActive(
                request.getIsActive() == null ? true : request.getIsActive());

        return convertToDTO(couponRepository.save(coupon));
    }

    @Transactional
    public void deleteCoupon(Long id) {

        Coupon coupon = couponRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Coupon not found"));

        coupon.setIsActive(false);
        couponRepository.save(coupon);
    }
}
