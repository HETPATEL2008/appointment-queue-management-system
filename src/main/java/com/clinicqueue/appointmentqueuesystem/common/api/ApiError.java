package com.clinicqueue.appointmentqueuesystem.common.api;

import com.clinicqueue.appointmentqueuesystem.common.exception.ErrorCode;
import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.time.Instant;
import java.util.Map;

@Getter
public class ApiError {

    private final ErrorCode code;
    private final String message;
    private final HttpStatus status;
    private final Instant timestamp;
    private final String path;
    private final Map<String, String> validationErrors;

    public ApiError(
            ErrorCode code,
            String message,
            HttpStatus status,
            String path,
            Map<String, String> validationErrors
    ) {
        this.timestamp = Instant.now();
        this.code = code;
        this.message = message;
        this.status = status;
        this.path = path;
        this.validationErrors = validationErrors;
    }
}
