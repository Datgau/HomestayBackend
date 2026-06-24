package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.response.UserResponse;
import com.mushroom.homestay.entity.User;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface UserMapper {
    UserResponse toResponse(User user);
}
