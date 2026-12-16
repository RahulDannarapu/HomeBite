
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.RefundRequestDTO;
import com.homebite.backend.dto.RefundResponseDTO;
import com.homebite.backend.service.RefundService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/refunds")
public class RefundController {

    private final RefundService refundService;

    public RefundController(RefundService refundService) {
        this.refundService = refundService;
    }

    @PostMapping
    public ResponseEntity<RefundResponseDTO> createRefund(
            @Valid @RequestBody RefundRequestDTO request) {

        return new ResponseEntity<>(
                refundService.createRefund(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<RefundResponseDTO>> getAllRefunds() {

        return ResponseEntity.ok(refundService.getAllRefunds());
    }

    @GetMapping("/{refundId}")
    public ResponseEntity<RefundResponseDTO> getRefundById(
            @PathVariable Long refundId) {

        return ResponseEntity.ok(
                refundService.getRefundById(refundId));
    }

    @GetMapping("/payment/{paymentId}")
    public ResponseEntity<List<RefundResponseDTO>> getRefundsByPaymentId(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                refundService.getRefundsByPaymentId(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<RefundResponseDTO>> getRefundsByOrderId(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                refundService.getRefundsByOrderId(orderId));
    }
}
