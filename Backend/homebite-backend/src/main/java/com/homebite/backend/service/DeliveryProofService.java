
package com.homebite.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DeliveryProofRequestDTO;
import com.homebite.backend.dto.DeliveryProofResponseDTO;
import com.homebite.backend.entity.DeliveryAssignment;
import com.homebite.backend.entity.DeliveryProof;
import com.homebite.backend.entity.User;
import com.homebite.backend.repository.DeliveryAssignmentRepository;
import com.homebite.backend.repository.DeliveryProofRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class DeliveryProofService {

    private final DeliveryProofRepository proofRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final DeliveryAssignmentRepository assignmentRepository;

    public DeliveryProofService(
            DeliveryProofRepository proofRepository,
            OrderRepository orderRepository,
            UserRepository userRepository,
            DeliveryAssignmentRepository assignmentRepository) {

        this.proofRepository = proofRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
        this.assignmentRepository = assignmentRepository;
    }

    private DeliveryProofResponseDTO convertToDTO(DeliveryProof proof) {

        DeliveryProofResponseDTO dto =
                new DeliveryProofResponseDTO();

        dto.setId(proof.getId());
        dto.setOrderId(proof.getOrderId());
        dto.setDeliveryPartnerId(proof.getDeliveryPartnerId());
        dto.setProofImageUrl(proof.getProofImageUrl());
        dto.setOtpVerified(proof.getOtpVerified());
        dto.setVerifiedAt(proof.getVerifiedAt());
        dto.setDeliveryNotes(proof.getDeliveryNotes());
        dto.setCreatedAt(proof.getCreatedAt());

        return dto;
    }

    public DeliveryProofResponseDTO createProof(
            DeliveryProofRequestDTO request) {

        // 1. Validate order
        if (!orderRepository.existsById(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found");
        }

        // 2. Validate delivery partner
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

        // 3. Prevent duplicate proof
        if (proofRepository.existsByOrderId(request.getOrderId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Delivery proof already exists for this order");
        }

        // 4. Validate delivery assignment
        List<DeliveryAssignment> assignments =
                assignmentRepository.findByOrderId(
                        request.getOrderId());

        boolean validAssignment = assignments.stream().anyMatch(
                assignment ->

                assignment.getDeliveryPartnerId().equals(
                        request.getDeliveryPartnerId())

                && (assignment.getAssignmentStatus()
                        == DeliveryAssignment.AssignmentStatus.PICKED_UP

                || assignment.getAssignmentStatus()
                        == DeliveryAssignment.AssignmentStatus.COMPLETED)
        );

        if (!validAssignment) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery proof can only be submitted by the assigned partner after pickup");
        }

        // 5. Create delivery proof
        DeliveryProof proof = new DeliveryProof();

        proof.setOrderId(request.getOrderId());
        proof.setDeliveryPartnerId(request.getDeliveryPartnerId());
        proof.setProofImageUrl(request.getProofImageUrl());
        proof.setDeliveryNotes(request.getDeliveryNotes());

        // OTP verification must be handled separately
        proof.setOtpVerified(false);
        proof.setVerifiedAt(null);

        DeliveryProof saved = proofRepository.save(proof);

        return convertToDTO(saved);
    }

    public List<DeliveryProofResponseDTO> getAllProofs() {

        return proofRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public DeliveryProofResponseDTO getProofById(Long id) {

        DeliveryProof proof = proofRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery proof not found"));

        return convertToDTO(proof);
    }

    public DeliveryProofResponseDTO getProofByOrder(Long orderId) {

        DeliveryProof proof = proofRepository.findByOrderId(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery proof not found for this order"));

        return convertToDTO(proof);
    }

    public List<DeliveryProofResponseDTO> getProofsByPartner(
            Long partnerId) {

        return proofRepository.findByDeliveryPartnerId(partnerId)
                .stream()
                .map(this::convertToDTO)
                .toList();
    }
}
