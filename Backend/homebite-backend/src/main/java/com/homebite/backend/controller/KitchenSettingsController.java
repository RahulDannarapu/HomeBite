
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.homebite.backend.dto.KitchenSettingsRequestDTO;
import com.homebite.backend.dto.KitchenSettingsResponseDTO;
import com.homebite.backend.service.KitchenSettingsService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/kitchen-settings")
public class KitchenSettingsController {

    private final KitchenSettingsService settingsService;

    public KitchenSettingsController(KitchenSettingsService settingsService) {
        this.settingsService = settingsService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public KitchenSettingsResponseDTO createSettings(
            @Valid @RequestBody KitchenSettingsRequestDTO request) {

        return settingsService.createSettings(request);
    }

    @GetMapping
    public List<KitchenSettingsResponseDTO> getAllSettings() {
        return settingsService.getAllSettings();
    }

    @GetMapping("/{id}")
    public KitchenSettingsResponseDTO getSettingsById(
            @PathVariable Long id) {

        return settingsService.getSettingsById(id);
    }

    @PutMapping("/{id}")
    public KitchenSettingsResponseDTO updateSettings(
            @PathVariable Long id,
            @Valid @RequestBody KitchenSettingsRequestDTO request) {

        return settingsService.updateSettings(id, request);
    }
}
