
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.PaymentRequestDTO;
import com.homebite.backend.dto.PaymentResponseDTO;
import com.homebite.backend.dto.MockPaymentRequestDTO;
import com.homebite.backend.service.PaymentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<PaymentResponseDTO> createPayment(
            @Valid @RequestBody PaymentRequestDTO request) {

        return new ResponseEntity<>(
                paymentService.createPayment(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<PaymentResponseDTO>> getAllPayments() {

        return ResponseEntity.ok(paymentService.getAllPayments());
    }

    @GetMapping("/{paymentId}")
    public ResponseEntity<PaymentResponseDTO> getPaymentById(
            @PathVariable Long paymentId) {

        return ResponseEntity.ok(
                paymentService.getPaymentById(paymentId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<PaymentResponseDTO>> getPaymentsByOrderId(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                paymentService.getPaymentsByOrderId(orderId));
    }

    // MOCK PAYMENT CONFIRMATION
    @PutMapping("/{paymentId}/mock-confirm")
    public ResponseEntity<PaymentResponseDTO> confirmMockPayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody MockPaymentRequestDTO request) {

        return ResponseEntity.ok(
                paymentService.confirmMockPayment(paymentId, request));
    }
}
