package com.clinicqueue.appointmentqueuesystem.user.service;

import com.clinicqueue.appointmentqueuesystem.auth.entity.Role;
import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.auth.repository.UserRepository;
import com.clinicqueue.appointmentqueuesystem.common.exception.ConflictException;
import com.clinicqueue.appointmentqueuesystem.common.exception.ResourceNotFoundException;
import com.clinicqueue.appointmentqueuesystem.security.userdetails.CustomUserDetails;
import com.clinicqueue.appointmentqueuesystem.user.dto.request.UpdateProfileRequest;
import com.clinicqueue.appointmentqueuesystem.user.dto.response.UserProfileResponse;
import com.clinicqueue.appointmentqueuesystem.user.mapper.UserMapper;
import com.clinicqueue.appointmentqueuesystem.user.service.impl.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @InjectMocks
    private UserServiceImpl userService;

    private User user;
    private UserProfileResponse profileResponse;

    @BeforeEach
    void setUp() {

        user = new User();
        user.setId(1L);
        user.setFullName("Het Patel");
        user.setEmail("het@example.com");
        user.setPhoneNumber("9876543210");
        user.setRole(Role.PATIENT);
        user.setActive(true);

        profileResponse = new UserProfileResponse();
        profileResponse.setId(1L);
        profileResponse.setFullName("Het Patel");
        profileResponse.setEmail("het@example.com");
        profileResponse.setPhoneNumber("9876543210");

        CustomUserDetails userDetails = new CustomUserDetails(user);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        userDetails,
                        null,
                        userDetails.getAuthorities()
                );

        SecurityContextHolder.getContext().setAuthentication(authentication);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getCurrentUserProfile_shouldReturnProfileSuccessfully() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userMapper.toProfileResponse(user))
                .thenReturn(profileResponse);

        UserProfileResponse result =
                userService.getCurrentUserProfile();

        assertNotNull(result);
        assertEquals(1L, result.getId());
        assertEquals("Het Patel", result.getFullName());
        assertEquals("het@example.com", result.getEmail());

        verify(userRepository).findById(1L);
        verify(userMapper).toProfileResponse(user);
    }

    @Test
    void getCurrentUserProfile_shouldThrowExceptionWhenUserNotFound() {

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.getCurrentUserProfile()
        );

        verify(userRepository).findById(1L);
        verifyNoInteractions(userMapper);
    }

    @Test
    void updateCurrentUserProfile_shouldUpdateProfileSuccessfully() {

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Het Patel Updated");
        request.setPhoneNumber("9988776655");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByPhoneNumberAndIdNot(
                "9988776655", 1L))
                .thenReturn(false);

        when(userRepository.save(user))
                .thenReturn(user);

        when(userMapper.toProfileResponse(user))
                .thenReturn(profileResponse);

        UserProfileResponse result =
                userService.updateCurrentUserProfile(request);

        assertNotNull(result);

        verify(userRepository).existsByPhoneNumberAndIdNot(
                "9988776655", 1L);

        verify(userMapper).updateUserFromRequest(request, user);
        verify(userRepository).save(user);
        verify(userMapper).toProfileResponse(user);
    }

    @Test
    void updateCurrentUserProfile_shouldThrowConflictWhenPhoneNumberAlreadyExists() {

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setPhoneNumber("9123456780");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByPhoneNumberAndIdNot(
                "9123456780", 1L))
                .thenReturn(true);

        assertThrows(
                ConflictException.class,
                () -> userService.updateCurrentUserProfile(request)
        );

        verify(userRepository).existsByPhoneNumberAndIdNot(
                "9123456780", 1L);

        verify(userRepository, never()).save(any(User.class));
        verify(userMapper, never())
                .updateUserFromRequest(any(), any());
    }

    @Test
    void updateCurrentUserProfile_shouldAllowExistingOwnPhoneNumber() {

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setPhoneNumber("9876543210");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.existsByPhoneNumberAndIdNot(
                "9876543210", 1L))
                .thenReturn(false);

        when(userRepository.save(user))
                .thenReturn(user);

        when(userMapper.toProfileResponse(user))
                .thenReturn(profileResponse);

        UserProfileResponse result =
                userService.updateCurrentUserProfile(request);

        assertNotNull(result);

        verify(userRepository).save(user);
        verify(userMapper).updateUserFromRequest(request, user);
    }

    @Test
    void updateCurrentUserProfile_shouldNotCheckPhoneWhenPhoneNumberIsNull() {

        UpdateProfileRequest request = new UpdateProfileRequest();
        request.setFullName("Updated Name");

        when(userRepository.findById(1L))
                .thenReturn(Optional.of(user));

        when(userRepository.save(user))
                .thenReturn(user);

        when(userMapper.toProfileResponse(user))
                .thenReturn(profileResponse);

        UserProfileResponse result =
                userService.updateCurrentUserProfile(request);

        assertNotNull(result);

        verify(userRepository, never())
                .existsByPhoneNumberAndIdNot(anyString(), anyLong());

        verify(userMapper).updateUserFromRequest(request, user);
        verify(userRepository).save(user);
    }

    @Test
    void updateCurrentUserProfile_shouldThrowExceptionWhenUserNotFound() {

        UpdateProfileRequest request = new UpdateProfileRequest();

        when(userRepository.findById(1L))
                .thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> userService.updateCurrentUserProfile(request)
        );

        verify(userRepository, never()).save(any(User.class));
        verifyNoInteractions(userMapper);
    }

    @Test
    void getCurrentUserProfile_shouldThrowExceptionWhenUserIsNotAuthenticated() {

        SecurityContextHolder.clearContext();

        assertThrows(
                AccessDeniedException.class,
                () -> userService.getCurrentUserProfile()
        );

        verifyNoInteractions(userRepository, userMapper);
    }

    @Test
    void getCurrentUserProfile_shouldThrowExceptionWhenPrincipalIsInvalid() {

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "invalid-user",
                        null
                )
        );

        assertThrows(
                AccessDeniedException.class,
                () -> userService.getCurrentUserProfile()
        );

        verifyNoInteractions(userRepository, userMapper);
    }
}
