
package com.homebite.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.DeliverySlotRequestDTO;
import com.homebite.backend.dto.DeliverySlotResponseDTO;
import com.homebite.backend.entity.DeliverySlot;
import com.homebite.backend.repository.DeliverySlotRepository;

@Service
public class DeliverySlotService {

    private final DeliverySlotRepository slotRepository;

    public DeliverySlotService(DeliverySlotRepository slotRepository) {
        this.slotRepository = slotRepository;
    }

    private DeliverySlotResponseDTO convertToDTO(DeliverySlot slot) {
        DeliverySlotResponseDTO dto = new DeliverySlotResponseDTO();

        dto.setId(slot.getId());
        dto.setSlotName(slot.getSlotName());
        dto.setStartTime(slot.getStartTime());
        dto.setEndTime(slot.getEndTime());
        dto.setMaxOrders(slot.getMaxOrders());
        dto.setBookedOrders(slot.getBookedOrders());
        dto.setIsActive(slot.getIsActive());
        dto.setCreatedAt(slot.getCreatedAt());

        return dto;
    }

    private void validateSlotTimes(DeliverySlotRequestDTO request) {
        if (!request.getEndTime().isAfter(request.getStartTime())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "End time must be after start time");
        }
    }

    public DeliverySlotResponseDTO createSlot(DeliverySlotRequestDTO request) {

        validateSlotTimes(request);

        String slotName = request.getSlotName().trim();

        if (slotRepository.existsBySlotName(slotName)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Slot name already exists");
        }

        DeliverySlot slot = new DeliverySlot();

        slot.setSlotName(slotName);
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setMaxOrders(request.getMaxOrders());
        slot.setBookedOrders(0);
        slot.setIsActive(request.getIsActive() != null
                ? request.getIsActive() : true);

        return convertToDTO(slotRepository.save(slot));
    }

    public List<DeliverySlotResponseDTO> getAllSlots() {
        return slotRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public List<DeliverySlotResponseDTO> getActiveSlots() {
        return slotRepository.findByIsActiveTrue()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public DeliverySlotResponseDTO getSlotById(Long id) {
        DeliverySlot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery slot not found"));

        return convertToDTO(slot);
    }

    public DeliverySlotResponseDTO updateSlot(
            Long id, DeliverySlotRequestDTO request) {

        validateSlotTimes(request);

        DeliverySlot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery slot not found"));

        String slotName = request.getSlotName().trim();

        if (!slot.getSlotName().equals(slotName)
                && slotRepository.existsBySlotName(slotName)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Slot name already exists");
        }

        if (request.getMaxOrders() < slot.getBookedOrders()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Maximum orders cannot be less than already booked orders");
        }

        slot.setSlotName(slotName);
        slot.setStartTime(request.getStartTime());
        slot.setEndTime(request.getEndTime());
        slot.setMaxOrders(request.getMaxOrders());

        if (request.getIsActive() != null) {
            slot.setIsActive(request.getIsActive());
        }

        return convertToDTO(slotRepository.save(slot));
    }

    public void deactivateSlot(Long id) {
        DeliverySlot slot = slotRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Delivery slot not found"));

        slot.setIsActive(false);
        slotRepository.save(slot);
    }

    // Reserve one booking for an order
    @Transactional
    public void reserveSlot(Long slotId) {

        DeliverySlot slot = slotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery slot not found"));

        if (!Boolean.TRUE.equals(slot.getIsActive())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "This delivery slot is inactive");
        }

        if (slot.getBookedOrders() >= slot.getMaxOrders()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "This delivery slot is fully booked");
        }

        slot.setBookedOrders(slot.getBookedOrders() + 1);

        slotRepository.save(slot);
    }

    // Release one booking when an order is cancelled or rejected
    @Transactional
    public void releaseSlot(Long slotId) {

        DeliverySlot slot = slotRepository.findByIdForUpdate(slotId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Delivery slot not found"));

        if (slot.getBookedOrders() > 0) {
            slot.setBookedOrders(slot.getBookedOrders() - 1);
            slotRepository.save(slot);
        }
    }
}
