package com.clinicqueue.appointmentqueuesystem.auth.entity;

import com.clinicqueue.appointmentqueuesystem.common.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "users")
@NoArgsConstructor
@Getter
@Setter
@ToString(callSuper = true)
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = false)
public class User extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "password_hash", nullable = false)
    @ToString.Exclude
    private String passwordHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Role role;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;


    // Patient profile fields

    @Column(name = "full_name", nullable = false, length = 150)
    @ToString.Exclude
    private String fullName;

    @Column(name = "phone_number", nullable = false, length = 15)
    @ToString.Exclude
    private String phoneNumber;

    @Column(name = "date_of_birth")
    @ToString.Exclude
    private LocalDate dateOfBirth;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    @ToString.Exclude
    private Gender gender;

    @Enumerated(EnumType.STRING)
    @Column(name = "blood_group", length = 20)
    @ToString.Exclude
    private BloodGroup bloodGroup;

    @ToString.Exclude
    private String address;
}
