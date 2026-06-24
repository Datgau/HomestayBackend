package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.response.ReviewResponse;
import com.mushroom.homestay.entity.Review;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ReviewMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    @Mapping(target = "userAvatarUrl", source = "user.avatarUrl")
    @Mapping(target = "roomId", source = "room.id")
    @Mapping(target = "bookingId", source = "booking.id")
    ReviewResponse toResponse(Review review);
}
