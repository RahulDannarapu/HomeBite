
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.DeliveryAssignmentRequestDTO;
import com.homebite.backend.dto.DeliveryAssignmentResponseDTO;
import com.homebite.backend.entity.DeliveryAssignment;
import com.homebite.backend.entity.DeliveryAssignment.AssignmentStatus;
import com.homebite.backend.service.DeliveryAssignmentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/delivery-assignments")
public class DeliveryAssignmentController {

    private final DeliveryAssignmentService assignmentService;

    public DeliveryAssignmentController(
            DeliveryAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<DeliveryAssignmentResponseDTO> createAssignment(
            @Valid @RequestBody DeliveryAssignmentRequestDTO request) {

        return new ResponseEntity<>(
                assignmentService.createAssignment(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<DeliveryAssignmentResponseDTO>> getAllAssignments() {

        return ResponseEntity.ok(
                assignmentService.getAllAssignments());
    }

    @GetMapping("/{id}")
    public ResponseEntity<DeliveryAssignmentResponseDTO> getAssignmentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                assignmentService.getAssignmentById(id));
    }

    @GetMapping("/order/{orderId}")
    public ResponseEntity<List<DeliveryAssignmentResponseDTO>> getAssignmentsByOrder(
            @PathVariable Long orderId) {

        return ResponseEntity.ok(
                assignmentService.getAssignmentsByOrder(orderId));
    }

    @GetMapping("/partner/{partnerId}")
    public ResponseEntity<List<DeliveryAssignmentResponseDTO>> getAssignmentsByPartner(
            @PathVariable Long partnerId) {

        return ResponseEntity.ok(
                assignmentService.getAssignmentsByPartner(partnerId));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<DeliveryAssignmentResponseDTO>> getAssignmentsByStatus(
            @PathVariable AssignmentStatus status) {

        return ResponseEntity.ok(
                assignmentService.getAssignmentsByStatus(status));
    }

    // Update delivery assignment status.
    @PutMapping("/{id}/status")
    public ResponseEntity<DeliveryAssignmentResponseDTO> updateAssignmentStatus(
            @PathVariable Long id,
            @RequestParam AssignmentStatus status,
            @RequestParam(required = false) String rejectionReason) {

        return ResponseEntity.ok(
                assignmentService.updateAssignmentStatus(
                        id, status, rejectionReason));
    }
}
