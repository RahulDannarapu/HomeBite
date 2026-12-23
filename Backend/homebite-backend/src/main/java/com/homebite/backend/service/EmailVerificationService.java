
package com.homebite.backend.service;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Locale;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.SendOtpRequestDTO;
import com.homebite.backend.dto.VerifyOtpRequestDTO;
import com.homebite.backend.entity.EmailVerification;
import com.homebite.backend.entity.User;
import com.homebite.backend.repository.EmailVerificationRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class EmailVerificationService {

    private static final Logger logger =
            LoggerFactory.getLogger(EmailVerificationService.class);

    private final EmailVerificationRepository verificationRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmailService emailService;

    private final SecureRandom secureRandom = new SecureRandom();

    public EmailVerificationService(
            EmailVerificationRepository verificationRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            EmailService emailService) {

        this.verificationRepository = verificationRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.emailService = emailService;
    }

    // Generate and send OTP
    public String sendOtp(SendOtpRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);
        String phone = request.getPhone().trim();

        if (userRepository.existsByEmail(email)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (userRepository.existsByPhone(phone)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered"
            );
        }

        LocalDateTime now = LocalDateTime.now();

        EmailVerification verification =
                verificationRepository.findByEmail(email).orElse(null);

        // Enforce 60-second resend cooldown
        if (verification != null &&
                verification.getLastSentAt() != null &&
                verification.getLastSentAt().plusSeconds(60).isAfter(now)) {

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Please wait 60 seconds before requesting another OTP"
            );
        }

        // Generate a six-digit OTP
        String otp = String.format(
                "%06d",
                secureRandom.nextInt(1_000_000)
        );

        if (verification == null) {
            verification = new EmailVerification();
        }

        verification.setEmail(email);
        verification.setName(request.getName().trim());
        verification.setPhone(phone);

        // Store hashed password
        verification.setPasswordHash(
                passwordEncoder.encode(request.getPassword())
        );

        // Store hashed OTP
        verification.setOtpHash(passwordEncoder.encode(otp));

        verification.setExpiresAt(now.plusMinutes(5));
        verification.setLastSentAt(now);
        verification.setAttempts(0);

        verificationRepository.save(verification);

        try {
            emailService.sendOtpEmail(email, otp);

        } catch (RuntimeException exception) {

            logger.error(
                    "Failed to send HomeBite OTP email.",
                    exception
            );

            verificationRepository.deleteByEmail(email);

            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Unable to send OTP email. Please try again later."
            );
        }

        return "OTP sent successfully to your email address";
    }

    // Verify OTP and create customer account
    public String verifyOtp(VerifyOtpRequestDTO request) {

        String email = request.getEmail().trim().toLowerCase(Locale.ROOT);

        EmailVerification verification =
                verificationRepository.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No active OTP found. Please request a new OTP."
                ));

        LocalDateTime now = LocalDateTime.now();

        // Check OTP expiry
        if (verification.getExpiresAt().isBefore(now)) {

            verificationRepository.deleteByEmail(email);

            throw new ResponseStatusException(
                    HttpStatus.GONE,
                    "OTP has expired. Please request a new OTP."
            );
        }

        // Maximum five incorrect attempts
        if (verification.getAttempts() >= 5) {

            verificationRepository.deleteByEmail(email);

            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Too many incorrect attempts. Please request a new OTP."
            );
        }

        // Compare entered OTP with stored BCrypt hash
        if (!passwordEncoder.matches(
                request.getOtp(),
                verification.getOtpHash())) {

            int attempts = verification.getAttempts() + 1;
            verification.setAttempts(attempts);

            if (attempts >= 5) {

                verificationRepository.deleteByEmail(email);

                throw new ResponseStatusException(
                        HttpStatus.TOO_MANY_REQUESTS,
                        "Maximum verification attempts reached. Please request a new OTP."
                );
            }

            verificationRepository.save(verification);

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Incorrect OTP. Attempts remaining: " + (5 - attempts)
            );
        }

        // Check duplicates again before creating account
        if (userRepository.existsByEmail(email)) {

            verificationRepository.deleteByEmail(email);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Email is already registered"
            );
        }

        if (userRepository.existsByPhone(verification.getPhone())) {

            verificationRepository.deleteByEmail(email);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Phone number is already registered"
            );
        }

        // Create customer only after successful verification
        User user = new User();

        user.setName(verification.getName());
        user.setEmail(verification.getEmail());
        user.setPhone(verification.getPhone());
        user.setPasswordHash(verification.getPasswordHash());
        user.setRole("CUSTOMER");
        user.setStatus("ACTIVE");

        userRepository.save(user);

        // Remove used OTP
        verificationRepository.deleteByEmail(email);

        return "Email verified successfully. Your HomeBite account has been created.";
    }
}
