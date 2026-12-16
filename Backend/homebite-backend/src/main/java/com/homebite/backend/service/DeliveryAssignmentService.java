
package com.homebite.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DeliveryAssignmentRequestDTO;
import com.homebite.backend.dto.DeliveryAssignmentResponseDTO;
import com.homebite.backend.entity.DeliveryAssignment;
import com.homebite.backend.entity.Order;
import com.homebite.backend.entity.User;
import com.homebite.backend.repository.DeliveryAssignmentRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class DeliveryAssignmentService {

    private final DeliveryAssignmentRepository assignmentRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public DeliveryAssignmentService(
            DeliveryAssignmentRepository assignmentRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.assignmentRepository = assignmentRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    private DeliveryAssignmentResponseDTO convertToDTO(
            DeliveryAssignment assignment) {

        DeliveryAssignmentResponseDTO dto =
                new DeliveryAssignmentResponseDTO();

        dto.setId(assignment.getId());
        dto.setOrderId(assignment.getOrderId());
        dto.setDeliveryPartnerId(assignment.getDeliveryPartnerId());
        dto.setAssignedAt(assignment.getAssignedAt());
        dto.setAcceptedAt(assignment.getAcceptedAt());
        dto.setCompletedAt(assignment.getCompletedAt());
        dto.setAssignmentStatus(assignment.getAssignmentStatus());
        dto.setRejectionReason(assignment.getRejectionReason());

        return dto;
    }

    @Transactional
    public DeliveryAssignmentResponseDTO createAssignment(
            DeliveryAssignmentRequestDTO request) {

        Order order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (order.getOrderType() != Order.OrderType.HOME_DELIVERY) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery partners cannot be assigned to self-pickup orders");
        }

        if (order.getStatus() != Order.OrderStatus.ACCEPTED
                && order.getStatus() != Order.OrderStatus.PREPARING
                && order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order must be ACCEPTED, PREPARING or OUT_FOR_DELIVERY");
        }

        User partner = userRepository.findById(
                request.getDeliveryPartnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery partner not found"));

        if (!"DELIVERY_PARTNER".equals(partner.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Selected user is not a delivery partner");
        }

        if (!"ACTIVE".equals(partner.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery partner account is not active");
        }

        boolean activeAssignmentExists =
                assignmentRepository.findByOrderId(request.getOrderId())
                        .stream()
                        .anyMatch(a ->
                                a.getAssignmentStatus()
                                        != DeliveryAssignment.AssignmentStatus.REJECTED
                                && a.getAssignmentStatus()
                                        != DeliveryAssignment.AssignmentStatus.CANCELLED
                                && a.getAssignmentStatus()
                                        != DeliveryAssignment.AssignmentStatus.COMPLETED);

        if (activeAssignmentExists) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This order already has an active delivery assignment");
        }

        DeliveryAssignment assignment = new DeliveryAssignment();

        assignment.setOrderId(request.getOrderId());
        assignment.setDeliveryPartnerId(request.getDeliveryPartnerId());
        assignment.setAssignmentStatus(
                DeliveryAssignment.AssignmentStatus.ASSIGNED);

        DeliveryAssignment saved = assignmentRepository.save(assignment);

        order.setDeliveryPartnerId(request.getDeliveryPartnerId());
        orderRepository.save(order);

        return convertToDTO(saved);
    }

    @Transactional
    public DeliveryAssignmentResponseDTO updateAssignmentStatus(
            Long assignmentId,
            DeliveryAssignment.AssignmentStatus newStatus,
            String rejectionReason) {

        DeliveryAssignment assignment =
                assignmentRepository.findById(assignmentId)
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Assignment not found"));

        DeliveryAssignment.AssignmentStatus currentStatus =
                assignment.getAssignmentStatus();

        boolean validTransition = false;

        if (currentStatus == DeliveryAssignment.AssignmentStatus.ASSIGNED) {
            validTransition =
                    newStatus == DeliveryAssignment.AssignmentStatus.ACCEPTED
                    || newStatus == DeliveryAssignment.AssignmentStatus.REJECTED
                    || newStatus == DeliveryAssignment.AssignmentStatus.CANCELLED;

        } else if (currentStatus == DeliveryAssignment.AssignmentStatus.ACCEPTED) {
            validTransition =
                    newStatus == DeliveryAssignment.AssignmentStatus.PICKED_UP
                    || newStatus == DeliveryAssignment.AssignmentStatus.CANCELLED;

        } else if (currentStatus == DeliveryAssignment.AssignmentStatus.PICKED_UP) {
            validTransition =
                    newStatus == DeliveryAssignment.AssignmentStatus.COMPLETED;
        }

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid assignment status transition from "
                            + currentStatus + " to " + newStatus);
        }

        if (newStatus == DeliveryAssignment.AssignmentStatus.ACCEPTED) {
            assignment.setAcceptedAt(LocalDateTime.now());
        }

        if (newStatus == DeliveryAssignment.AssignmentStatus.REJECTED) {

            if (rejectionReason == null || rejectionReason.trim().isEmpty()) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Rejection reason is required");
            }

            assignment.setRejectionReason(rejectionReason.trim());
        }

        if (newStatus == DeliveryAssignment.AssignmentStatus.COMPLETED) {

            assignment.setCompletedAt(LocalDateTime.now());

            Order order = orderRepository.findById(assignment.getOrderId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Order not found"));

            if (order.getStatus() != Order.OrderStatus.OUT_FOR_DELIVERY) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Order must be OUT_FOR_DELIVERY before completion");
            }

            order.setStatus(Order.OrderStatus.DELIVERED);
            orderRepository.save(order);
        }

        assignment.setAssignmentStatus(newStatus);

        DeliveryAssignment updated =
                assignmentRepository.save(assignment);

        return convertToDTO(updated);
    }

    public List<DeliveryAssignmentResponseDTO> getAllAssignments() {
        return assignmentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public DeliveryAssignmentResponseDTO getAssignmentById(Long id) {
        DeliveryAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Assignment not found"));

        return convertToDTO(assignment);
    }

    public List<DeliveryAssignmentResponseDTO> getAssignmentsByOrder(
            Long orderId) {

        return assignmentRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<DeliveryAssignmentResponseDTO> getAssignmentsByPartner(
            Long partnerId) {

        return assignmentRepository.findByDeliveryPartnerId(partnerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<DeliveryAssignmentResponseDTO> getAssignmentsByStatus(
            DeliveryAssignment.AssignmentStatus status) {

        return assignmentRepository.findByAssignmentStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
}
