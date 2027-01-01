package com.clinicqueue.appointmentqueuesystem.auth.service;

import com.clinicqueue.appointmentqueuesystem.auth.dto.AuthResult;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.LoginRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.request.RegisterRequest;
import com.clinicqueue.appointmentqueuesystem.auth.dto.response.AuthResponse;
import com.clinicqueue.appointmentqueuesystem.auth.entity.Role;
import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.auth.repository.UserRepository;
import com.clinicqueue.appointmentqueuesystem.auth.service.impl.AuthServiceImpl;
import com.clinicqueue.appointmentqueuesystem.common.exception.ConflictException;
import com.clinicqueue.appointmentqueuesystem.security.jwt.JwtService;

import com.clinicqueue.appointmentqueuesystem.security.userdetails.CustomUserDetails;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;
    private LoginRequest loginRequest;

    @BeforeEach
    void setUp() {

        registerRequest = new RegisterRequest();
        registerRequest.setEmail("test@example.com");
        registerRequest.setPassword("Test@12345");

        loginRequest = new LoginRequest();
        loginRequest.setEmail("test@example.com");
        loginRequest.setPassword("Test@12345");
    }

    @Test
    void register_shouldRegisterNewUserSuccessfully() {

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        var result = authService.register(registerRequest);

        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("mock-jwt-token");

        AuthResponse response = result.user();

        assertThat(response.getEmail()).isEqualTo("test@example.com");
        assertThat(response.getRole()).isEqualTo("PATIENT");

        verify(userRepository).existsByEmail("test@example.com");
        verify(passwordEncoder).encode("Test@12345");
        verify(userRepository).save(any(User.class));
        verify(jwtService).generateToken(any());
    }

    @Test
    void register_shouldNormalizeEmail() {

        registerRequest.setEmail("  TEST@EXAMPLE.COM  ");

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(false);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        var result = authService.register(registerRequest);

        assertThat(result.user().getEmail())
                .isEqualTo("test@example.com");

        verify(userRepository).existsByEmail("test@example.com");
    }

    @Test
    void register_shouldThrowConflictExceptionForDuplicateEmail() {

        when(userRepository.existsByEmail("test@example.com"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> authService.register(registerRequest)
        );

        verify(userRepository, never()).save(any(User.class));
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void register_shouldRegisterSuccessfullyWithUniquePhoneNumber() {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Het Patel");
        request.setEmail("het@example.com");
        request.setPhoneNumber("9876543210");
        request.setPassword("Test@12345");

        when(userRepository.existsByEmail("het@example.com"))
                .thenReturn(false);

        when(userRepository.existsByPhoneNumber("9876543210"))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> {
                    User savedUser = invocation.getArgument(0);
                    savedUser.setId(1L);
                    return savedUser;
                });

        when(jwtService.generateToken(any(CustomUserDetails.class)))
                .thenReturn("mock-jwt-token");

        AuthResult result = authService.register(request);

        assertNotNull(result);

        verify(userRepository).existsByPhoneNumber("9876543210");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void register_shouldThrowConflictExceptionWhenPhoneNumberAlreadyExists() {

        RegisterRequest request = new RegisterRequest();
        request.setFullName("Het Patel");
        request.setEmail("het2@example.com");
        request.setPhoneNumber("9876543210");
        request.setPassword("Test@12345");

        when(userRepository.existsByEmail("het2@example.com"))
                .thenReturn(false);

        when(userRepository.existsByPhoneNumber("9876543210"))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> authService.register(request)
        );

        verify(userRepository).existsByPhoneNumber("9876543210");
        verify(userRepository, never()).save(any(User.class));
    }

    @Test
    void register_shouldAssignPatientRole() {

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(passwordEncoder.encode(anyString()))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        authService.register(registerRequest);

        verify(userRepository).save(argThat(user ->
                user.getRole() == Role.PATIENT
                        && user.isActive()
                        && user.getEmail().equals("test@example.com")
        ));
    }

    @Test
    void register_shouldStoreEncodedPassword() {

        when(userRepository.existsByEmail(anyString()))
                .thenReturn(false);

        when(passwordEncoder.encode("Test@12345"))
                .thenReturn("encodedPassword");

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        authService.register(registerRequest);

        verify(userRepository).save(argThat(user ->
                user.getPasswordHash().equals("encodedPassword")
        ));
    }

    @Test
    void login_shouldLoginSuccessfully() {

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.PATIENT);
        user.setActive(true);

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(null);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        var result = authService.login(loginRequest);

        assertThat(result).isNotNull();
        assertThat(result.accessToken()).isEqualTo("mock-jwt-token");
        assertThat(result.user().getEmail()).isEqualTo("test@example.com");

        verify(authenticationManager).authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ));

        verify(jwtService).generateToken(any());
    }

    @Test
    void login_shouldThrowBadCredentialsExceptionForIncorrectPassword() {

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(loginRequest)
        );

        verify(userRepository, never()).findByEmail(anyString());
    }

    @Test
    void login_shouldNormalizeEmail() {

        loginRequest.setEmail("  TEST@EXAMPLE.COM  ");

        User user = new User();
        user.setEmail("test@example.com");
        user.setPasswordHash("encodedPassword");
        user.setRole(Role.PATIENT);
        user.setActive(true);

        when(authenticationManager.authenticate(any(
                UsernamePasswordAuthenticationToken.class
        ))).thenReturn(null);

        when(userRepository.findByEmail("test@example.com"))
                .thenReturn(Optional.of(user));

        when(jwtService.generateToken(any()))
                .thenReturn("mock-jwt-token");

        authService.login(loginRequest);

        verify(userRepository).findByEmail("test@example.com");
    }
}
