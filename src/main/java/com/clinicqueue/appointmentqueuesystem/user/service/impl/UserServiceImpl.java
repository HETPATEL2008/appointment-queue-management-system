package com.clinicqueue.appointmentqueuesystem.user.service.impl;

import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.auth.repository.UserRepository;
import com.clinicqueue.appointmentqueuesystem.common.exception.ConflictException;
import com.clinicqueue.appointmentqueuesystem.common.exception.ResourceNotFoundException;
import com.clinicqueue.appointmentqueuesystem.security.userdetails.CustomUserDetails;
import com.clinicqueue.appointmentqueuesystem.user.dto.request.UpdateProfileRequest;
import com.clinicqueue.appointmentqueuesystem.user.dto.response.UserProfileResponse;
import com.clinicqueue.appointmentqueuesystem.user.mapper.UserMapper;
import com.clinicqueue.appointmentqueuesystem.user.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUserProfile() {

        Long userId = getCurrentAuthenticatedUserId();

        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> {
                    log.warn("User profile not found with id: {}", userId);
                    return new ResourceNotFoundException("Profile not found.");
                });

        log.info("User profile retrieved successfully: userId={}", userId);

        return userMapper.toProfileResponse(user);
    }

    @Override
    @Transactional
    public UserProfileResponse updateCurrentUserProfile(UpdateProfileRequest request) {

        Long userId = getCurrentAuthenticatedUserId();

        User user = userRepository
                .findById(userId)
                .orElseThrow(() -> {
                    log.warn("User profile not found with id: {}", userId);
                    return new ResourceNotFoundException("Profile not found.");
                });

        if (request.getPhoneNumber() != null &&
                userRepository.existsByPhoneNumberAndIdNot(
                        request.getPhoneNumber(), userId)) {

            throw new ConflictException(
                    "Phone number is already registered."
            );
        }

        userMapper.updateUserFromRequest(request, user);

        User updatedUser = userRepository.save(user);

        log.info("User profile updated successfully: userId={}", userId);

        return userMapper.toProfileResponse(updatedUser);
    }


    // Helper Method(s)

    private Long getCurrentAuthenticatedUserId() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new AccessDeniedException("User is not authenticated.");
        }

        Object principal = authentication.getPrincipal();

        if (!(principal instanceof CustomUserDetails userDetails)) {
            throw new AccessDeniedException("Invalid authenticated user.");
        }

        return userDetails.getId();
    }
}
