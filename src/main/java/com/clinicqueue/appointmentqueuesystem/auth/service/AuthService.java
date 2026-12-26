package com.clinicqueue.appointmentqueuesystem.auth.service;

import com.clinicqueue.appointmentqueuesystem.auth.dto.AuthResult;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.LoginRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.RegisterRequest;

public interface AuthService {

    AuthResult register(RegisterRequest request);

    AuthResult login(LoginRequest request);
}
