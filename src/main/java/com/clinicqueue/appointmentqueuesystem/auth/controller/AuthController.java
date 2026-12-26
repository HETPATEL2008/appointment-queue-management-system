package com.clinicqueue.appointmentqueuesystem.auth.controller;

import com.clinicqueue.appointmentqueuesystem.auth.dto.AuthResult;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.LoginRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.RegisterRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.response.AuthResponse;
import com.clinicqueue.appointmentqueuesystem.auth.service.AuthService;
import com.clinicqueue.appointmentqueuesystem.common.api.ApiResponse;
import com.clinicqueue.appointmentqueuesystem.common.api.ApiStatus;
import com.clinicqueue.appointmentqueuesystem.security.service.AuthCookieService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final AuthCookieService authCookieService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(
            @Valid @RequestBody RegisterRequest request) {

        AuthResult result = authService.register(request);

        ApiResponse<AuthResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.CREATED,
                        "Account registered successfully.",
                        result.user()
                );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .header(HttpHeaders.SET_COOKIE,
                        authCookieService
                                .createAccessTokenCookie(result.accessToken())
                                .toString()
                )
                .body(apiResponse);
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(
            @Valid @RequestBody LoginRequest request) {

        AuthResult result = authService.login(request);

        ApiResponse<AuthResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Login successful.",
                        result.user()
                );

        return ResponseEntity
                .ok()
                .header(
                        HttpHeaders.SET_COOKIE,
                        authCookieService
                                .createAccessTokenCookie(result.accessToken())
                                .toString()
                )
                .body(apiResponse);
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout() {
        return ResponseEntity
                .noContent()
                .header(
                        HttpHeaders.SET_COOKIE,
                        authCookieService
                                .clearAccessTokenCookie()
                                .toString()
                )
                .build();
    }
}
