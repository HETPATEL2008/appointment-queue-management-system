package com.clinicqueue.appointmentqueuesystem.auth.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class AuthResponse {

    private Long userId;
    private String email;
    private String role;
}
