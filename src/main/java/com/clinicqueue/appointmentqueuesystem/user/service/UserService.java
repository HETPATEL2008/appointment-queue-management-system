package com.clinicqueue.appointmentqueuesystem.user.service;

import com.clinicqueue.appointmentqueuesystem.user.dto.request.UpdateProfileRequest;
import com.clinicqueue.appointmentqueuesystem.user.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getCurrentUserProfile();

    UserProfileResponse updateCurrentUserProfile(UpdateProfileRequest request);
}
