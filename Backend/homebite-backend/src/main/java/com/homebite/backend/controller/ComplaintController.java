
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.ComplaintRequestDTO;
import com.homebite.backend.dto.ComplaintResponseDTO;
import com.homebite.backend.entity.Complaint.ComplaintStatus;
import com.homebite.backend.service.ComplaintService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/complaints")
public class ComplaintController {

    private final ComplaintService complaintService;

    public ComplaintController(ComplaintService complaintService) {
        this.complaintService = complaintService;
    }

    @PostMapping
    public ResponseEntity<ComplaintResponseDTO> createComplaint(
            @Valid @RequestBody ComplaintRequestDTO request) {

        return new ResponseEntity<>(
                complaintService.createComplaint(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<ComplaintResponseDTO>> getAllComplaints() {
        return ResponseEntity.ok(complaintService.getAllComplaints());
    }

    @GetMapping("/{id}")
    public ResponseEntity<ComplaintResponseDTO> getComplaintById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                complaintService.getComplaintById(id));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ComplaintResponseDTO>> getComplaintsByUser(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByUser(userId));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<ComplaintResponseDTO>> getComplaintsByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByOrder(orderId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<ComplaintResponseDTO>> getComplaintsByStatus(
            @PathVariable ComplaintStatus status) {

        return ResponseEntity.ok(
                complaintService.getComplaintsByStatus(status));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<ComplaintResponseDTO> updateComplaintStatus(
            @PathVariable Long id,
            @RequestParam ComplaintStatus status,
            @RequestParam(required = false) String resolutionNotes,
            @RequestParam(required = false) Long refundId) {

        return ResponseEntity.ok(
                complaintService.updateComplaintStatus(
                        id, status, resolutionNotes, refundId));
    }
}
