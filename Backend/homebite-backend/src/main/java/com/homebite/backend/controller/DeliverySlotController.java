
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.DeliverySlotRequestDTO;
import com.homebite.backend.dto.DeliverySlotResponseDTO;
import com.homebite.backend.service.DeliverySlotService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/delivery-slots")
public class DeliverySlotController {

    private final DeliverySlotService slotService;

    public DeliverySlotController(DeliverySlotService slotService) {
        this.slotService = slotService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliverySlotResponseDTO createSlot(
            @Valid @RequestBody DeliverySlotRequestDTO request) {
        return slotService.createSlot(request);
    }

    @GetMapping
    public List<DeliverySlotResponseDTO> getAllSlots() {
        return slotService.getAllSlots();
    }

    @GetMapping("/active")
    public List<DeliverySlotResponseDTO> getActiveSlots() {
        return slotService.getActiveSlots();
    }

    @GetMapping("/{id}")
    public DeliverySlotResponseDTO getSlotById(@PathVariable Long id) {
        return slotService.getSlotById(id);
    }

    @PutMapping("/{id}")
    public DeliverySlotResponseDTO updateSlot(
            @PathVariable Long id,
            @Valid @RequestBody DeliverySlotRequestDTO request) {
        return slotService.updateSlot(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateSlot(@PathVariable Long id) {
        slotService.deactivateSlot(id);
    }
}
