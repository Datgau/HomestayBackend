package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.response.BookingResponse;
import com.mushroom.homestay.entity.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    @Mapping(target = "roomId", source = "room.id")
    @Mapping(target = "roomName", source = "room.name")
    @Mapping(target = "roomNumber", source = "room.roomNumber")
    BookingResponse toResponse(Booking booking);
}
