
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.DeliveryProofRequestDTO;
import com.homebite.backend.dto.DeliveryProofResponseDTO;
import com.homebite.backend.service.DeliveryProofService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/delivery-proofs")
public class DeliveryProofController {

    private final DeliveryProofService proofService;

    public DeliveryProofController(DeliveryProofService proofService) {
        this.proofService = proofService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryProofResponseDTO createProof(
            @Valid @RequestBody DeliveryProofRequestDTO request) {
        return proofService.createProof(request);
    }

    @GetMapping
    public List<DeliveryProofResponseDTO> getAllProofs() {
        return proofService.getAllProofs();
    }

    @GetMapping("/{id}")
    public DeliveryProofResponseDTO getProofById(@PathVariable Long id) {
        return proofService.getProofById(id);
    }

    @GetMapping("/order/{orderId}")
    public DeliveryProofResponseDTO getProofByOrder(
            @PathVariable Long orderId) {
        return proofService.getProofByOrder(orderId);
    }

    @GetMapping("/partner/{partnerId}")
    public List<DeliveryProofResponseDTO> getProofsByPartner(
            @PathVariable Long partnerId) {
        return proofService.getProofsByPartner(partnerId);
    }
}
