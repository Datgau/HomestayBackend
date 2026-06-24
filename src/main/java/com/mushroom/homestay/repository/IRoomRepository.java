package com.mushroom.homestay.repository;

import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.enums.RoomStatus;
import com.mushroom.homestay.enums.RoomType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface IRoomRepository extends JpaRepository<Room, Long> {

    Page<Room> findByStatus(RoomStatus status, Pageable pageable);

    Page<Room> findByRoomTypeAndStatus(RoomType roomType, RoomStatus status, Pageable pageable);

    @Query("""
        SELECT r FROM Room r
        WHERE r.status = 'AVAILABLE'
        AND r.capacity >= :guests
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.status NOT IN ('CANCELLED')
            AND b.checkInDate < :checkOut
            AND b.checkOutDate > :checkIn
        )
    """)
    Page<Room> findAvailableRooms(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            Pageable pageable
    );

    @Query("""
        SELECT r FROM Room r
        WHERE r.status = 'AVAILABLE'
        AND r.capacity >= :guests
        AND (:roomType IS NULL OR r.roomType = :roomType)
        AND r.pricePerNight BETWEEN :minPrice AND :maxPrice
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.status NOT IN ('CANCELLED')
            AND b.checkInDate < :checkOut
            AND b.checkOutDate > :checkIn
        )
    """)
    Page<Room> searchAvailableRooms(
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            @Param("roomType") RoomType roomType,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    boolean existsByRoomNumber(String roomNumber);
}
