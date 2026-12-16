
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.DeliveryTrackingRequestDTO;
import com.homebite.backend.dto.DeliveryTrackingResponseDTO;
import com.homebite.backend.entity.DeliveryTracking.DeliveryStatus;
import com.homebite.backend.service.DeliveryTrackingService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/delivery-tracking")
public class DeliveryTrackingController {

    private final DeliveryTrackingService trackingService;

    public DeliveryTrackingController(DeliveryTrackingService trackingService) {
        this.trackingService = trackingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DeliveryTrackingResponseDTO createTracking(
            @Valid @RequestBody DeliveryTrackingRequestDTO request) {
        return trackingService.createTracking(request);
    }

    @GetMapping
    public List<DeliveryTrackingResponseDTO> getAllTracking() {
        return trackingService.getAllTracking();
    }

    @GetMapping("/{id}")
    public DeliveryTrackingResponseDTO getTrackingById(@PathVariable Long id) {
        return trackingService.getTrackingById(id);
    }

    @GetMapping("/order/{orderId}")
    public List<DeliveryTrackingResponseDTO> getTrackingByOrder(
            @PathVariable Long orderId) {
        return trackingService.getTrackingByOrder(orderId);
    }

    @GetMapping("/partner/{partnerId}")
    public List<DeliveryTrackingResponseDTO> getTrackingByPartner(
            @PathVariable Long partnerId) {
        return trackingService.getTrackingByPartner(partnerId);
    }

    @GetMapping("/status/{status}")
    public List<DeliveryTrackingResponseDTO> getTrackingByStatus(
            @PathVariable DeliveryStatus status) {
        return trackingService.getTrackingByStatus(status);
    }
}
