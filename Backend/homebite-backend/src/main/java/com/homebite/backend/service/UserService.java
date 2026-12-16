
package com.homebite.backend.service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.AuthResponseDTO;
import com.homebite.backend.dto.LoginRequestDTO;
import com.homebite.backend.dto.UserRequestDTO;
import com.homebite.backend.dto.UserResponseDTO;
import com.homebite.backend.dto.UpdateUserRequestDTO;

import com.homebite.backend.entity.User;
import com.homebite.backend.repository.UserRepository;
import com.homebite.backend.security.JwtService;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public UserService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            JwtService jwtService) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    // Convert User entity into UserResponseDTO
    private UserResponseDTO convertToDTO(User user) {

        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhone(),
                user.getRole(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt(),
                user.getLastSeenAt()
        );
    }

    // Register a new customer
    public UserResponseDTO registerUser(UserRequestDTO request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // Encrypt password before saving
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Customers cannot choose their own role
        user.setRole("CUSTOMER");
        user.setStatus("ACTIVE");

        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    // Register a delivery partner
    public UserResponseDTO registerDeliveryPartner(
            UserRequestDTO request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (userRepository.existsByPhone(request.getPhone())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered"
            );
        }

        User user = new User();

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // Encrypt delivery partner password
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Assign role from backend
        user.setRole("DELIVERY_PARTNER");
        user.setStatus("ACTIVE");

        User savedUser = userRepository.save(user);

        return convertToDTO(savedUser);
    }

    // Login an existing user and generate JWT
    public AuthResponseDTO loginUser(LoginRequestDTO request) {

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "Invalid email or password"
                ));

        // Verify entered password against BCrypt hash
        if (!passwordEncoder.matches(
                request.getPassword(),
                user.getPasswordHash())) {

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid email or password"
            );
        }

        // Check account status
        if (!"ACTIVE".equals(user.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Your account is not active"
            );
        }

        // Record login activity for delivery partners
        if ("DELIVERY_PARTNER".equals(user.getRole())) {
            user.setLastSeenAt(LocalDateTime.now());
            user = userRepository.save(user);
        }

        // Generate JWT token
        String token = jwtService.generateToken(user);

        // Return JWT token along with user details
        return new AuthResponseDTO(
                token,
                convertToDTO(user)
        );
    }

    // Update customer profile
    public UserResponseDTO updateUser(
            Long id,
            UpdateUserRequestDTO request) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                ));

        // Check whether another user already uses this email
        if (userRepository.existsByEmailAndIdNot(
                request.getEmail(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        // Check whether another user already uses this phone
        if (userRepository.existsByPhoneAndIdNot(
                request.getPhone(), id)) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered"
            );
        }

        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setPhone(request.getPhone());

        // Password, role and status remain unchanged
        User updatedUser = userRepository.save(user);

        return convertToDTO(updatedUser);
    }

    // Get user by email
    public UserResponseDTO getUserByEmail(String email) {

        return userRepository.findByEmail(email)
                .map(this::convertToDTO)
                .orElse(null);
    }

    // Get user by phone
    public UserResponseDTO getUserByPhone(String phone) {

        return userRepository.findByPhone(phone)
                .map(this::convertToDTO)
                .orElse(null);
    }

    // Check whether email exists
    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    // Check whether phone exists
    public boolean phoneExists(String phone) {
        return userRepository.existsByPhone(phone);
    }

    // Get all users
    public List<UserResponseDTO> getAllUsers() {

        return userRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Get user by ID
    public Optional<UserResponseDTO> getUserById(Long id) {

        return userRepository.findById(id)
                .map(this::convertToDTO);
    }
}
