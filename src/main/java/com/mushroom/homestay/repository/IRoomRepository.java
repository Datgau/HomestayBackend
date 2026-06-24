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
import java.time.LocalDateTime;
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

    // Time-based search (for hourly bookings)
    @Query("""
        SELECT r FROM Room r
        WHERE r.status = 'AVAILABLE'
        AND r.capacity >= :guests
        AND (:roomType IS NULL OR r.roomType = :roomType)
        AND r.pricePerNight BETWEEN :minPrice AND :maxPrice
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.status NOT IN ('CANCELLED')
            AND b.checkInTime < :checkOut
            AND b.checkOutTime > :checkIn
        )
    """)
    Page<Room> searchAvailableRoomsByTime(
            @Param("checkIn") LocalDateTime checkIn,
            @Param("checkOut") LocalDateTime checkOut,
            @Param("guests") Integer guests,
            @Param("roomType") RoomType roomType,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    boolean existsByRoomNumber(String roomNumber);

    // Branch-based searches
    Page<Room> findByBranchId(Long branchId, Pageable pageable);
    
    Page<Room> findByBranchIdAndStatus(Long branchId, RoomStatus status, Pageable pageable);

    @Query("""
        SELECT r FROM Room r
        WHERE r.branch.id = :branchId
        AND r.status = 'AVAILABLE'
        AND r.capacity >= :guests
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.status NOT IN ('CANCELLED')
            AND b.checkInDate < :checkOut
            AND b.checkOutDate > :checkIn
        )
    """)
    Page<Room> findAvailableRoomsByBranch(
            @Param("branchId") Long branchId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            Pageable pageable
    );

    @Query("""
        SELECT r FROM Room r
        WHERE r.branch.id = :branchId
        AND r.status = 'AVAILABLE'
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
    Page<Room> searchAvailableRoomsByBranch(
            @Param("branchId") Long branchId,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            @Param("roomType") RoomType roomType,
            @Param("minPrice") BigDecimal minPrice,
            @Param("maxPrice") BigDecimal maxPrice,
            Pageable pageable
    );

    // Search rooms by branch location
    @Query("""
        SELECT r FROM Room r
        WHERE r.status = 'AVAILABLE'
        AND r.capacity >= :guests
        AND (LOWER(r.branch.city) LIKE LOWER(CONCAT('%', :location, '%'))
             OR LOWER(r.branch.province) LIKE LOWER(CONCAT('%', :location, '%'))
             OR LOWER(r.branch.address) LIKE LOWER(CONCAT('%', :location, '%')))
        AND r.id NOT IN (
            SELECT b.room.id FROM Booking b
            WHERE b.status NOT IN ('CANCELLED')
            AND b.checkInDate < :checkOut
            AND b.checkOutDate > :checkIn
        )
    """)
    Page<Room> findAvailableRoomsByLocation(
            @Param("location") String location,
            @Param("checkIn") LocalDate checkIn,
            @Param("checkOut") LocalDate checkOut,
            @Param("guests") Integer guests,
            Pageable pageable
    );

    // Count rooms by branch
    Long countByBranchId(Long branchId);
    
    Long countByBranchIdAndStatus(Long branchId, RoomStatus status);
}
