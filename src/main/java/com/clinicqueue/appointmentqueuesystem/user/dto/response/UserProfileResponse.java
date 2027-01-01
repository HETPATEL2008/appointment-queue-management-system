package com.clinicqueue.appointmentqueuesystem.user.dto.response;

import com.clinicqueue.appointmentqueuesystem.auth.entity.BloodGroup;
import com.clinicqueue.appointmentqueuesystem.auth.entity.Gender;
import lombok.Data;

import java.time.Instant;
import java.time.LocalDate;

@Data
public class UserProfileResponse {

    private Long id;
    private String fullName;
    private String email;
    private String phoneNumber;
    private LocalDate dateOfBirth;
    private Gender gender;
    private BloodGroup bloodGroup;
    private String address;
    private String role;
    private Instant createdAt;
    private Instant updatedAt;
}
