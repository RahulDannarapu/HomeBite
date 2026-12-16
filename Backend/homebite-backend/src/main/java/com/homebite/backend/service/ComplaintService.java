
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.ComplaintRequestDTO;
import com.homebite.backend.dto.ComplaintResponseDTO;
import com.homebite.backend.entity.Complaint;
import com.homebite.backend.entity.Complaint.ComplaintStatus;
import com.homebite.backend.repository.ComplaintRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.RefundRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class ComplaintService {

    private final ComplaintRepository complaintRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final RefundRepository refundRepository;

    public ComplaintService(
            ComplaintRepository complaintRepository,
            UserRepository userRepository,
            OrderRepository orderRepository,
            RefundRepository refundRepository) {

        this.complaintRepository = complaintRepository;
        this.userRepository = userRepository;
        this.orderRepository = orderRepository;
        this.refundRepository = refundRepository;
    }

    private ComplaintResponseDTO convertToDTO(Complaint complaint) {

        ComplaintResponseDTO dto = new ComplaintResponseDTO();

        dto.setId(complaint.getId());
        dto.setOrderId(complaint.getOrderId());
        dto.setUserId(complaint.getUserId());
        dto.setComplaintType(complaint.getComplaintType());
        dto.setDescription(complaint.getDescription());
        dto.setComplaintStatus(complaint.getComplaintStatus());
        dto.setResolutionNotes(complaint.getResolutionNotes());
        dto.setRefundId(complaint.getRefundId());
        dto.setCreatedAt(complaint.getCreatedAt());
        dto.setUpdatedAt(complaint.getUpdatedAt());

        return dto;
    }

    @Transactional
    public ComplaintResponseDTO createComplaint(ComplaintRequestDTO request) {

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "User not found");
        }

        var order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Order not found"));

        if (!order.getCustomerId().equals(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "This order does not belong to the user");
        }

        Complaint complaint = new Complaint();

        complaint.setOrderId(request.getOrderId());
        complaint.setUserId(request.getUserId());
        complaint.setComplaintType(request.getComplaintType());
        complaint.setDescription(request.getDescription());
        complaint.setComplaintStatus(ComplaintStatus.OPEN);

        return convertToDTO(complaintRepository.save(complaint));
    }

    public List<ComplaintResponseDTO> getAllComplaints() {
        return complaintRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public ComplaintResponseDTO getComplaintById(Long id) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"));

        return convertToDTO(complaint);
    }

    public List<ComplaintResponseDTO> getComplaintsByUser(Long userId) {
        return complaintRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ComplaintResponseDTO> getComplaintsByOrder(Long orderId) {
        return complaintRepository.findByOrderId(orderId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<ComplaintResponseDTO> getComplaintsByStatus(
            ComplaintStatus status) {

        return complaintRepository.findByComplaintStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public ComplaintResponseDTO updateComplaintStatus(
            Long id,
            ComplaintStatus status,
            String resolutionNotes,
            Long refundId) {

        Complaint complaint = complaintRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Complaint not found"));

        if (refundId != null) {

            var refund = refundRepository.findById(refundId)
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND, "Refund not found"));

            if (!refund.getOrderId().equals(complaint.getOrderId())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Refund does not belong to this complaint's order");
            }
        }

        complaint.setComplaintStatus(status);
        complaint.setResolutionNotes(resolutionNotes);
        complaint.setRefundId(refundId);

        return convertToDTO(complaintRepository.save(complaint));
    }
}
