
package com.homebite.backend.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.KitchenSettingsRequestDTO;
import com.homebite.backend.dto.KitchenSettingsResponseDTO;
import com.homebite.backend.entity.KitchenSettings;
import com.homebite.backend.repository.KitchenSettingsRepository;

@Service
public class KitchenSettingsService {

    private final KitchenSettingsRepository settingsRepository;

    public KitchenSettingsService(KitchenSettingsRepository settingsRepository) {
        this.settingsRepository = settingsRepository;
    }

    private KitchenSettingsResponseDTO convertToDTO(KitchenSettings settings) {

        KitchenSettingsResponseDTO dto = new KitchenSettingsResponseDTO();

        dto.setId(settings.getId());
        dto.setKitchenName(settings.getKitchenName());
        dto.setContactPhone(settings.getContactPhone());
        dto.setAddress(settings.getAddress());
        dto.setOpeningTime(settings.getOpeningTime());
        dto.setClosingTime(settings.getClosingTime());
        dto.setDeliveryRadiusKm(settings.getDeliveryRadiusKm());
        dto.setDeliveryChargePerKm(settings.getDeliveryChargePerKm());
        dto.setMinimumOrderAmount(settings.getMinimumOrderAmount());
        dto.setIsOpen(settings.getIsOpen());
        dto.setAcceptsOrders(settings.getAcceptsOrders());
        dto.setUpdatedAt(settings.getUpdatedAt());

        return dto;
    }

    private void validateSettings(KitchenSettingsRequestDTO request) {

        if (request.getOpeningTime() != null &&
            request.getClosingTime() != null &&
            !request.getClosingTime().isAfter(request.getOpeningTime())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Closing time must be after opening time");
        }

        if (request.getDeliveryRadiusKm() == null ||
            request.getDeliveryRadiusKm().signum() <= 0) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Delivery radius must be greater than zero");
        }
    }

    private void updateEntity(
            KitchenSettings settings,
            KitchenSettingsRequestDTO request) {

        settings.setKitchenName(request.getKitchenName().trim());
        settings.setContactPhone(request.getContactPhone());
        settings.setAddress(request.getAddress());
        settings.setOpeningTime(request.getOpeningTime());
        settings.setClosingTime(request.getClosingTime());
        settings.setDeliveryRadiusKm(request.getDeliveryRadiusKm());
        settings.setDeliveryChargePerKm(request.getDeliveryChargePerKm());
        settings.setMinimumOrderAmount(request.getMinimumOrderAmount());
        settings.setIsOpen(request.getIsOpen());
        settings.setAcceptsOrders(request.getAcceptsOrders());
    }

    public KitchenSettingsResponseDTO createSettings(
            KitchenSettingsRequestDTO request) {

        validateSettings(request);

        if (settingsRepository.count() > 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Kitchen settings already exist");
        }

        KitchenSettings settings = new KitchenSettings();

        updateEntity(settings, request);

        KitchenSettings savedSettings = settingsRepository.save(settings);

        return convertToDTO(savedSettings);
    }

    public List<KitchenSettingsResponseDTO> getAllSettings() {

        return settingsRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    public KitchenSettingsResponseDTO getSettingsById(Long id) {

        KitchenSettings settings = settingsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kitchen settings not found"));

        return convertToDTO(settings);
    }

    public KitchenSettingsResponseDTO updateSettings(
            Long id,
            KitchenSettingsRequestDTO request) {

        validateSettings(request);

        KitchenSettings settings = settingsRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kitchen settings not found"));

        updateEntity(settings, request);

        KitchenSettings updatedSettings = settingsRepository.save(settings);

        return convertToDTO(updatedSettings);
    }
}
