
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
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.AddressRequestDTO;
import com.homebite.backend.dto.AddressResponseDTO;
import com.homebite.backend.service.AddressService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/addresses")
public class AddressController {

    private final AddressService addressService;

    public AddressController(AddressService addressService) {
        this.addressService = addressService;
    }

    // Add a new address
    @PostMapping
    public ResponseEntity<AddressResponseDTO> addAddress(
            @Valid @RequestBody AddressRequestDTO request) {

        AddressResponseDTO savedAddress =
                addressService.addAddress(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(savedAddress);
    }

    // Get all addresses of a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<AddressResponseDTO>> getAddressesByUserId(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                addressService.getAddressesByUserId(userId)
        );
    }

    // Get default address of a user
    @GetMapping("/user/{userId}/default")
    public ResponseEntity<AddressResponseDTO> getDefaultAddress(
            @PathVariable Long userId) {

        return ResponseEntity.ok(
                addressService.getDefaultAddress(userId)
        );
    }

    // Update an existing address
    @PutMapping("/{addressId}/user/{userId}")
    public ResponseEntity<AddressResponseDTO> updateAddress(
            @PathVariable Long addressId,
            @PathVariable Long userId,
            @Valid @RequestBody AddressRequestDTO request) {

        AddressResponseDTO updatedAddress =
                addressService.updateAddress(
                        addressId,
                        userId,
                        request
                );

        return ResponseEntity.ok(updatedAddress);
    }

    // Delete an existing address
    @DeleteMapping("/{addressId}/user/{userId}")
    public ResponseEntity<Void> deleteAddress(
            @PathVariable Long addressId,
            @PathVariable Long userId) {

        addressService.deleteAddress(addressId, userId);

        return ResponseEntity.noContent().build();
    }
}
