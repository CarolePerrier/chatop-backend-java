package com.chatop.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.chatop.dto.UserResponse;
import com.chatop.entity.User;

@Mapper(
        componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface UserMapper {

    UserResponse toResponse(User user);
}
