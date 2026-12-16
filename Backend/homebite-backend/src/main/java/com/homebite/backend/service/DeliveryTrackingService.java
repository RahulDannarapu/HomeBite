
package com.homebite.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DeliveryTrackingRequestDTO;
import com.homebite.backend.dto.DeliveryTrackingResponseDTO;
import com.homebite.backend.entity.DeliveryAssignment;
import com.homebite.backend.entity.DeliveryTracking;
import com.homebite.backend.entity.DeliveryTracking.DeliveryStatus;
import com.homebite.backend.entity.User;
import com.homebite.backend.repository.DeliveryAssignmentRepository;
import com.homebite.backend.repository.DeliveryTrackingRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class DeliveryTrackingService {

    private final DeliveryTrackingRepository trackingRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DeliveryAssignmentRepository assignmentRepository;

    public DeliveryTrackingService(
            DeliveryTrackingRepository trackingRepository,
            OrderRepository orderRepository,
            UserRepository userRepository,
            DeliveryAssignmentRepository assignmentRepository) {

        this.trackingRepository = trackingRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    private DeliveryTrackingResponseDTO convertToDTO(
            DeliveryTracking tracking) {

        DeliveryTrackingResponseDTO dto =
                new DeliveryTrackingResponseDTO();

        dto.setId(tracking.getId());
        dto.setOrderId(tracking.getOrderId());
        dto.setDeliveryPartnerId(tracking.getDeliveryPartnerId());
        dto.setLatitude(tracking.getLatitude());
        dto.setLongitude(tracking.getLongitude());
        dto.setDeliveryStatus(tracking.getDeliveryStatus());
        dto.setRecordedAt(tracking.getRecordedAt());

        return dto;
    }

    public DeliveryTrackingResponseDTO createTracking(
            DeliveryTrackingRequestDTO request) {

        // 1. Check whether the order exists
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found");
        }

        // 2. Retrieve and validate the delivery partner
        User partner = userRepository.findById(
                request.getDeliveryPartnerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery partner not found"));

        if (!"DELIVERY_PARTNER".equalsIgnoreCase(partner.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is not a delivery partner");
        }

        if (!"ACTIVE".equalsIgnoreCase(partner.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery partner account is not active");
        }

        // 3. Check the delivery assignment
        List<DeliveryAssignment> assignments =
                assignmentRepository.findByOrderId(
                        request.getOrderId());

        boolean assigned = assignments.stream().anyMatch(assignment ->

                assignment.getDeliveryPartnerId().equals(
                        request.getDeliveryPartnerId())

                && assignment.getAssignmentStatus()
                        != DeliveryAssignment.AssignmentStatus.REJECTED

                && assignment.getAssignmentStatus()
                        != DeliveryAssignment.AssignmentStatus.CANCELLED

                && assignment.getAssignmentStatus()
                        != DeliveryAssignment.AssignmentStatus.COMPLETED
        );

        if (!assigned) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "No active delivery assignment found for this partner and order");
        }

        // 4. Create the tracking record
        DeliveryTracking tracking = new DeliveryTracking();

        tracking.setOrderId(request.getOrderId());
        tracking.setDeliveryPartnerId(request.getDeliveryPartnerId());
        tracking.setLatitude(request.getLatitude());
        tracking.setLongitude(request.getLongitude());
        tracking.setDeliveryStatus(request.getDeliveryStatus());

        DeliveryTracking saved = trackingRepository.save(tracking);

        return convertToDTO(saved);
    }

    public List<DeliveryTrackingResponseDTO> getAllTracking() {

        return trackingRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public DeliveryTrackingResponseDTO getTrackingById(Long id) {

        DeliveryTracking tracking = trackingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Tracking record not found"));

        return convertToDTO(tracking);
    }

    public List<DeliveryTrackingResponseDTO> getTrackingByOrder(
            Long orderId) {

        return trackingRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<DeliveryTrackingResponseDTO> getTrackingByPartner(
            Long partnerId) {

        return trackingRepository.findByDeliveryPartnerId(partnerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<DeliveryTrackingResponseDTO> getTrackingByStatus(
            DeliveryStatus status) {

        return trackingRepository.findByDeliveryStatus(status)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
