package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.request.RoomRequest;
import com.mushroom.homestay.dto.response.RoomResponse;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.RoomImage;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "imageUrls", expression = "java(mapImageUrls(room))")
    RoomResponse toResponse(Room room);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "totalReviews", ignore = true)
    Room toEntity(RoomRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "totalReviews", ignore = true)
    void updateFromRequest(RoomRequest request, @MappingTarget Room room);

    default List<String> mapImageUrls(Room room) {
        if (room.getImages() == null) return List.of();
        return room.getImages().stream()
                .sorted(java.util.Comparator.comparingInt(RoomImage::getSortOrder))
                .map(RoomImage::getImageUrl)
                .toList();
    }
}
