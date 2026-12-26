package com.clinicqueue.appointmentqueuesystem.security.service;

import com.clinicqueue.appointmentqueuesystem.auth.entity.Role;
import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.auth.repository.UserRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CustomUserDetailsServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private CustomUserDetailsService userDetailsService;

    @Test
    void loadUserByUsername_shouldReturnUserDetails() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.PATIENT);
        user.setActive(true);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        var userDetails =
                userDetailsService.loadUserByUsername("test@example.com");

        assertThat(userDetails).isNotNull();
        assertThat(userDetails.getUsername())
                .isEqualTo("test@example.com");

        assertThat(userDetails.getPassword())
                .isEqualTo("encodedPassword");

        verify(userRepository).findByEmail("test@example.com");
    }

    @Test
    void loadUserByUsername_shouldThrowExceptionWhenUserDoesNotExist() {

        when(userRepository.findByEmail("unknown@example.com"))
                .thenReturn(Optional.empty());

        assertThrows(
                UsernameNotFoundException.class,
                () -> userDetailsService.loadUserByUsername(
                        "unknown@example.com"
                )
        );

        verify(userRepository).findByEmail("unknown@example.com");
    }

    @Test
    void loadUserByUsername_shouldReturnCorrectRoleAuthority() {

        User user = new User();
        user.setEmail("doctor@example.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.DOCTOR);
        user.setActive(true);

        when(userRepository.findByEmail("doctor@example.com"))
                .thenReturn(Optional.of(user));

        var userDetails =
                userDetailsService.loadUserByUsername("doctor@example.com");

        assertThat(userDetails.getAuthorities())
                .extracting("authority")
                .containsExactly("ROLE_DOCTOR");
    }

    @Test
    void loadUserByUsername_shouldDisableInactiveUser() {

        User user = new User();
        user.setEmail("inactive@example.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.PATIENT);
        user.setActive(false);

        when(userRepository.findByEmail("inactive@example.com"))
                .thenReturn(Optional.of(user));

        var userDetails =
                userDetailsService.loadUserByUsername("inactive@example.com");

        assertThat(userDetails.isEnabled()).isFalse();
    }
}
