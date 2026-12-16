
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.CouponUsageRequestDTO;
import com.homebite.backend.dto.CouponUsageResponseDTO;
import com.homebite.backend.service.CouponUsageService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/coupon-usages")
public class CouponUsageController {

    private final CouponUsageService couponUsageService;

    public CouponUsageController(CouponUsageService couponUsageService) {
        this.couponUsageService = couponUsageService;
    }

    @PostMapping
    public ResponseEntity<CouponUsageResponseDTO> recordCouponUsage(
            @Valid @RequestBody CouponUsageRequestDTO request) {

        return new ResponseEntity<>(
                couponUsageService.recordCouponUsage(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CouponUsageResponseDTO>> getAllCouponUsages() {
        return ResponseEntity.ok(couponUsageService.getAllCouponUsages());
    }

    @GetMapping("/{id}")
    public ResponseEntity<CouponUsageResponseDTO> getCouponUsageById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                couponUsageService.getCouponUsageById(id));
    }

    @GetMapping("/coupon/{couponId}")
    public ResponseEntity<List<CouponUsageResponseDTO>> getUsagesByCoupon(
            @PathVariable Long couponId) {

        return ResponseEntity.ok(
                couponUsageService.getUsagesByCoupon(couponId));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CouponUsageResponseDTO>> getUsagesByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                couponUsageService.getUsagesByUser(userId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<CouponUsageResponseDTO>> getUsagesByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                couponUsageService.getUsagesByOrder(orderId));
    }
}
