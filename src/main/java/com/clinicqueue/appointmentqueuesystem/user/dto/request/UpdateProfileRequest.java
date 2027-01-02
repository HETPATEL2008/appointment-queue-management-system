package com.clinicqueue.appointmentqueuesystem.user.dto.request;

import com.clinicqueue.appointmentqueuesystem.auth.entity.BloodGroup;
import com.clinicqueue.appointmentqueuesystem.auth.entity.Gender;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

@Data
public class UpdateProfileRequest {

    @Size(max = 150, message = "Full name must not exceed 150 characters")
    private String fullName;

    @Pattern(
            regexp = "^[0-9]{10}$",
            message = "Phone number must contain exactly 10 digits"
    )
    private String phoneNumber;

    @Past(message = "Please enter a valid date of birth")
    private LocalDate dateOfBirth;

    private Gender gender;

    private BloodGroup bloodGroup;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;
}
