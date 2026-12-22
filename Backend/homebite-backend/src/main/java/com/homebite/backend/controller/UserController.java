
package com.homebite.backend.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.AuthResponseDTO;
import com.homebite.backend.dto.LoginRequestDTO;
import com.homebite.backend.dto.SendOtpRequestDTO;
import com.homebite.backend.dto.VerifyOtpRequestDTO;
import com.homebite.backend.dto.UserRequestDTO;
import com.homebite.backend.dto.UserResponseDTO;
import com.homebite.backend.dto.UpdateUserRequestDTO;

import com.homebite.backend.service.EmailVerificationService;
import com.homebite.backend.service.UserService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final EmailVerificationService emailVerificationService;

    public UserController(
            UserService userService,
            EmailVerificationService emailVerificationService) {

        this.userService = userService;
        this.emailVerificationService = emailVerificationService;
    }

    // Step 1: Send customer registration OTP
    @PostMapping("/register/send-otp")
    public ResponseEntity<String> sendRegistrationOtp(
            @Valid @RequestBody SendOtpRequestDTO request) {

        String response = emailVerificationService.sendOtp(request);

        return ResponseEntity.ok(response);
    }

    // Step 2: Verify OTP and create customer account
    @PostMapping("/register/verify-otp")
    public ResponseEntity<String> verifyRegistrationOtp(
            @Valid @RequestBody VerifyOtpRequestDTO request) {

        String response = emailVerificationService.verifyOtp(request);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Direct customer registration disabled to prevent OTP bypass
    @PostMapping("/register")
    public ResponseEntity<String> registerUser() {

        return ResponseEntity.status(HttpStatus.GONE)
                .body("Direct registration is disabled. Please register using email OTP verification.");
    }

    // Register a delivery partner
    @PostMapping("/admin/register-delivery-partner")
    public ResponseEntity<UserResponseDTO> registerDeliveryPartner(
            @Valid @RequestBody UserRequestDTO request) {

        UserResponseDTO registeredUser =
                userService.registerDeliveryPartner(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(registeredUser);
    }

    // Login and return JWT token
    @PostMapping("/login")
    public ResponseEntity<AuthResponseDTO> loginUser(
            @Valid @RequestBody LoginRequestDTO request) {

        AuthResponseDTO loggedInUser =
                userService.loginUser(request);

        return ResponseEntity.ok(loggedInUser);
    }

    // Get all users
    @GetMapping
    public ResponseEntity<List<UserResponseDTO>> getAllUsers() {

        return ResponseEntity.ok(userService.getAllUsers());
    }

    // Get user by ID
    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDTO> getUserById(
            @PathVariable Long id) {

        Optional<UserResponseDTO> user =
                userService.getUserById(id);

        return user.map(ResponseEntity::ok)
                   .orElse(ResponseEntity.notFound().build());
    }

    // Update customer profile
    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDTO> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequestDTO request) {

        UserResponseDTO updatedUser =
                userService.updateUser(id, request);

        return ResponseEntity.ok(updatedUser);
    }

    // Get user by email
    @GetMapping("/email/{email}")
    public ResponseEntity<UserResponseDTO> getUserByEmail(
            @PathVariable String email) {

        UserResponseDTO user =
                userService.getUserByEmail(email);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
    }

    // Get user by phone
    @GetMapping("/phone/{phone}")
    public ResponseEntity<UserResponseDTO> getUserByPhone(
            @PathVariable String phone) {

        UserResponseDTO user =
                userService.getUserByPhone(phone);

        if (user == null) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(user);
    }
}
