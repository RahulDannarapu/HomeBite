
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.RefundRequestDTO;
import com.homebite.backend.dto.RefundResponseDTO;
import com.homebite.backend.entity.Order;
import com.homebite.backend.entity.Payment;
import com.homebite.backend.entity.Refund;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.PaymentRepository;
import com.homebite.backend.repository.RefundRepository;

@Service
public class RefundService {

    private final RefundRepository refundRepository;
    private final PaymentRepository paymentRepository;
    private final OrderRepository orderRepository;

    public RefundService(
            RefundRepository refundRepository,
            PaymentRepository paymentRepository,
            OrderRepository orderRepository) {

        this.refundRepository = refundRepository;
        this.paymentRepository = paymentRepository;
        this.orderRepository = orderRepository;
    }

    private RefundResponseDTO convertToDTO(Refund refund) {

        RefundResponseDTO dto = new RefundResponseDTO();

        dto.setId(refund.getId());
        dto.setPaymentId(refund.getPaymentId());
        dto.setOrderId(refund.getOrderId());
        dto.setRefundAmount(refund.getRefundAmount());
        dto.setRefundReason(refund.getRefundReason());
        dto.setRefundStatus(refund.getRefundStatus());
        dto.setTransactionReference(refund.getTransactionReference());
        dto.setProcessedAt(refund.getProcessedAt());
        dto.setCreatedAt(refund.getCreatedAt());
        dto.setUpdatedAt(refund.getUpdatedAt());

        return dto;
    }

    public RefundResponseDTO createRefund(RefundRequestDTO request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        Payment payment = paymentRepository.findById(request.getPaymentId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment not found"));

        if (!payment.getOrderId().equals(order.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Payment does not belong to this order");
        }

        if (payment.getPaymentStatus() != Payment.PaymentStatus.SUCCESS) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Only successful payments can be refunded");
        }

        if (request.getRefundAmount().compareTo(payment.getAmount()) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Refund amount cannot exceed payment amount");
        }

        BigDecimal previousRefunds = refundRepository
                .findByPaymentId(payment.getId())
                .stream()
                .filter(refund ->
                        refund.getRefundStatus() != Refund.RefundStatus.FAILED)
                .map(Refund::getRefundAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal remainingAmount = payment.getAmount()
                .subtract(previousRefunds);

        if (request.getRefundAmount().compareTo(remainingAmount) > 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Refund amount exceeds the remaining refundable amount");
        }

        Refund refund = new Refund();

        refund.setPaymentId(payment.getId());
        refund.setOrderId(order.getId());
        refund.setRefundAmount(request.getRefundAmount());
        refund.setRefundReason(request.getRefundReason());
        refund.setRefundStatus(Refund.RefundStatus.PENDING);

        Refund savedRefund = refundRepository.save(refund);

        return convertToDTO(savedRefund);
    }

    public List<RefundResponseDTO> getAllRefunds() {

        return refundRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public RefundResponseDTO getRefundById(Long refundId) {

        Refund refund = refundRepository.findById(refundId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Refund not found"));

        return convertToDTO(refund);
    }

    public List<RefundResponseDTO> getRefundsByPaymentId(Long paymentId) {

        if (!paymentRepository.existsById(paymentId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Payment not found");
        }

        return refundRepository.findByPaymentId(paymentId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<RefundResponseDTO> getRefundsByOrderId(Long orderId) {

        if (!orderRepository.existsById(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Order not found");
        }

        return refundRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
