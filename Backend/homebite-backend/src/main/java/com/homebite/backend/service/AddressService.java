
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.AddressRequestDTO;
import com.homebite.backend.dto.AddressResponseDTO;
import com.homebite.backend.entity.Address;
import com.homebite.backend.repository.AddressRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    public AddressService(
            AddressRepository addressRepository,
            UserRepository userRepository) {

        this.addressRepository = addressRepository;
        this.userRepository = userRepository;
    }

    // Convert Address entity into response DTO
    private AddressResponseDTO convertToDTO(Address address) {

        return new AddressResponseDTO(
                address.getAddressId(),
                address.getUserId(),
                address.getAddressLabel(),
                address.getRecipientName(),
                address.getPhone(),
                address.getAddressLine(),
                address.getLandmark(),
                address.getCity(),
                address.getState(),
                address.getPostalCode(),
                address.getIsDefault(),
                address.getCreatedAt()
        );
    }

    // Add a new address
    @Transactional
    public AddressResponseDTO addAddress(AddressRequestDTO request) {

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        boolean makeDefault =
                Boolean.TRUE.equals(request.getIsDefault());

        if (makeDefault) {

            List<Address> existingAddresses =
                    addressRepository.findByUserId(request.getUserId());

            for (Address existingAddress : existingAddresses) {
                existingAddress.setIsDefault(false);
            }

            addressRepository.saveAll(existingAddresses);
        }

        Address address = new Address();

        address.setUserId(request.getUserId());
        address.setAddressLabel(request.getAddressLabel());
        address.setRecipientName(request.getRecipientName());
        address.setPhone(request.getPhone());
        address.setAddressLine(request.getAddressLine());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());

        // First address automatically becomes default
        address.setIsDefault(
                makeDefault ||
                !addressRepository.existsByUserId(request.getUserId())
        );

        Address savedAddress = addressRepository.save(address);

        return convertToDTO(savedAddress);
    }

    // Get all addresses of a user
    public List<AddressResponseDTO> getAddressesByUserId(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        return addressRepository.findByUserId(userId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get default address of a user
    public AddressResponseDTO getDefaultAddress(Long userId) {

        if (!userRepository.existsById(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        List<Address> addresses =
                addressRepository.findByUserIdAndIsDefaultTrue(userId);

        if (addresses.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Default address not found"
            );
        }

        return convertToDTO(addresses.get(0));
    }

    // Update an existing address
    @Transactional
    public AddressResponseDTO updateAddress(
            Long addressId,
            Long userId,
            AddressRequestDTO request) {

        Address address = addressRepository
                .findByAddressIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));

        boolean makeDefault =
                Boolean.TRUE.equals(request.getIsDefault());

        if (makeDefault) {

            List<Address> existingAddresses =
                    addressRepository.findByUserId(userId);

            for (Address existingAddress : existingAddresses) {
                existingAddress.setIsDefault(false);
            }
        }

        address.setAddressLabel(request.getAddressLabel());
        address.setRecipientName(request.getRecipientName());
        address.setPhone(request.getPhone());
        address.setAddressLine(request.getAddressLine());
        address.setLandmark(request.getLandmark());
        address.setCity(request.getCity());
        address.setState(request.getState());
        address.setPostalCode(request.getPostalCode());

        if (makeDefault) {
            address.setIsDefault(true);
        }

        Address updatedAddress = addressRepository.save(address);

        return convertToDTO(updatedAddress);
    }

    // Delete an existing address
    @Transactional
    public void deleteAddress(Long addressId, Long userId) {

        Address address = addressRepository
                .findByAddressIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Address not found"
                ));

        addressRepository.delete(address);
    }
}
