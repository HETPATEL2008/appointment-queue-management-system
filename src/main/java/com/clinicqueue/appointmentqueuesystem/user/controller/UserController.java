package com.clinicqueue.appointmentqueuesystem.user.controller;

import com.clinicqueue.appointmentqueuesystem.common.api.ApiResponse;
import com.clinicqueue.appointmentqueuesystem.common.api.ApiStatus;
import com.clinicqueue.appointmentqueuesystem.user.dto.request.UpdateProfileRequest;
import com.clinicqueue.appointmentqueuesystem.user.dto.response.UserProfileResponse;
import com.clinicqueue.appointmentqueuesystem.user.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users/me")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> getCurrentUserProfile() {

        UserProfileResponse response = userService.getCurrentUserProfile();

        ApiResponse<UserProfileResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Profile retrieved successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }

    @PatchMapping
    public ResponseEntity<ApiResponse<UserProfileResponse>> updateCurrentUserProfile(
            @Valid @RequestBody UpdateProfileRequest request) {

        UserProfileResponse response = userService.updateCurrentUserProfile(request);

        ApiResponse<UserProfileResponse> apiResponse =
                new ApiResponse<>(
                        true,
                        ApiStatus.SUCCESS,
                        "Profile updated successfully.",
                        response
                );

        return ResponseEntity
                .status(HttpStatus.OK)
                .body(apiResponse);
    }
}
