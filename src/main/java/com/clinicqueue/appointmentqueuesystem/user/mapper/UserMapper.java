package com.clinicqueue.appointmentqueuesystem.user.mapper;

import com.clinicqueue.appointmentqueuesystem.auth.entity.User;
import com.clinicqueue.appointmentqueuesystem.user.dto.request.UpdateProfileRequest;
import com.clinicqueue.appointmentqueuesystem.user.dto.response.UserProfileResponse;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @BeanMapping(
            nullValuePropertyMappingStrategy =
                    NullValuePropertyMappingStrategy.IGNORE
    )
    void updateUserFromRequest(
            UpdateProfileRequest request,
            @MappingTarget User user
    );

    UserProfileResponse toProfileResponse(User user);
}
