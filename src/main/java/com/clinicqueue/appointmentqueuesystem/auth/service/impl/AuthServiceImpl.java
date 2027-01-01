package com.clinicqueue.appointmentqueuesystem.auth.service.impl;

import com.clinicqueue.appointmentqueuesystem.auth.dto.AuthResult;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.LoginRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.RegisterRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.response.AuthResponse;
import com.clinicqueue.appointmentqueuesystem.auth.entity.Role;
import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.auth.repository.UserRepository;
import com.clinicqueue.appointmentqueuesystem.auth.service.AuthService;
import com.clinicqueue.appointmentqueuesystem.common.exception.ConflictException;
import com.clinicqueue.appointmentqueuesystem.security.jwt.JwtService;
import com.clinicqueue.appointmentqueuesystem.security.userdetails.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Override
    @Transactional
    public AuthResult register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            log.warn("An account with email {} already exists.", email);
            throw new ConflictException("An account with this email already exists.");
        }

        if (userRepository.existsByPhoneNumber(request.getPhoneNumber())) {
            log.warn("An account with phone number {} already exists.",
                    request.getPhoneNumber());

            throw new ConflictException(
                    "An account with this phone number already exists."
            );
        }

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(email);
        user.setPhoneNumber(request.getPhoneNumber());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRole(Role.PATIENT);
        user.setActive(true);

        User savedUser = userRepository.save(user);

        CustomUserDetails userDetails = new CustomUserDetails(savedUser);

        String accessToken = jwtService.generateToken(userDetails);

        AuthResponse response = createAuthResponse(savedUser);

        log.info("User registered successfully with ID: {}", savedUser.getId());

        return new AuthResult(accessToken, response);
    }

    @Override
    @Transactional(readOnly = true)
    public AuthResult login(LoginRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        email,
                        request.getPassword()
                )
        );

        User user = userRepository
                .findByEmail(email)
                .orElseThrow(() -> new IllegalStateException("User not found."));

        CustomUserDetails userDetails = new CustomUserDetails(user);

        String accessToken = jwtService.generateToken(userDetails);

        AuthResponse response = createAuthResponse(user);

        log.info("User logged in successfully with ID: {}", user.getId());

        return new AuthResult(accessToken, response);
    }

    private AuthResponse createAuthResponse(User user) {
        return new AuthResponse(
                user.getId(),
                user.getEmail(),
                user.getRole().name()
        );
    }
}
