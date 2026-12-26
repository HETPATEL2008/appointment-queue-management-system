package com.clinicqueue.appointmentqueuesystem.auth.dto;

import com.clinicqueue.appointmentqueuesystem.auth.dto.response.AuthResponse;

public record AuthResult(
        String accessToken,
        AuthResponse user
) {}
