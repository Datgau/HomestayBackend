package com.mushroom.homestay.mapper;

import com.mushroom.homestay.dto.request.RoomRequest;
import com.mushroom.homestay.dto.response.RoomResponse;
import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.RoomImage;
import org.mapstruct.*;

import java.math.BigDecimal;
import java.math.RoundingMode;

import java.util.List;

@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true)
)
public interface RoomMapper {

    @Mapping(target = "imageUrls", expression = "java(mapImageUrls(room))")
    @Mapping(target = "branchId", source = "branch.id")
    @Mapping(target = "branchName", source = "branch.name")
    @Mapping(target = "branchAddress", source = "branch.address")
    @Mapping(target = "branchCity", source = "branch.city")
    @Mapping(target = "branchProvince", source = "branch.province")
    @Mapping(target = "pricePerHour", expression = "java(calculatePricePerHour(room.getPricePerNight()))")
    RoomResponse toResponse(Room room);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "reviews", ignore = true)
    @Mapping(target = "images", ignore = true)
    @Mapping(target = "averageRating", ignore = true)
    @Mapping(target = "totalReviews", ignore = true)
    @Mapping(target = "branch", ignore = true)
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
    @Mapping(target = "branch", ignore = true)
    void updateFromRequest(RoomRequest request, @MappingTarget Room room);

    default List<String> mapImageUrls(Room room) {
        if (room.getImages() == null) return List.of();
        return room.getImages().stream()
                .sorted(java.util.Comparator.comparingInt(RoomImage::getSortOrder))
                .map(RoomImage::getImageUrl)
                .toList();
    }

    default BigDecimal calculatePricePerHour(BigDecimal pricePerNight) {
        if (pricePerNight == null) return BigDecimal.ZERO;
        return pricePerNight.divide(BigDecimal.valueOf(24), 2, RoundingMode.HALF_UP);
    }
}
