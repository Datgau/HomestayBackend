package com.mushroom.homestay.config;

import com.mushroom.homestay.entity.Room;
import com.mushroom.homestay.entity.User;
import com.mushroom.homestay.enums.Role;
import com.mushroom.homestay.enums.RoomStatus;
import com.mushroom.homestay.enums.RoomType;
import com.mushroom.homestay.repository.IRoomRepository;
import com.mushroom.homestay.repository.IUserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final IUserRepository userRepository;
    private final IRoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initializeAdminUser();
        initializeSampleRooms();
    }

    private void initializeAdminUser() {
        if (!userRepository.existsByEmail("admin@mushroom.com")) {
            User admin = User.builder()
                    .email("admin@mushroom.com")
                    .password(passwordEncoder.encode("admin123"))
                    .fullName("Administrator")
                    .phone("0123456789")
                    .role(Role.ADMIN)
                    .build();
            userRepository.save(admin);
            log.info("Admin user created: admin@mushroom.com / admin123");
        }
    }

    private void initializeSampleRooms() {
        if (roomRepository.count() == 0) {
            Room[] rooms = {
                Room.builder()
                    .roomNumber("101")
                    .name("Deluxe Single Room")
                    .description("Cozy single room with garden view")
                    .roomType(RoomType.SINGLE)
                    .status(RoomStatus.AVAILABLE)
                    .pricePerNight(new BigDecimal("500000"))
                    .capacity(1)
                    .amenities("WiFi, AC, TV, Mini-fridge")
                    .build(),
                
                Room.builder()
                    .roomNumber("201")
                    .name("Superior Double Room")
                    .description("Spacious double room with mountain view")
                    .roomType(RoomType.DOUBLE)
                    .status(RoomStatus.AVAILABLE)
                    .pricePerNight(new BigDecimal("800000"))
                    .capacity(2)
                    .amenities("WiFi, AC, TV, Mini-fridge, Balcony")
                    .build(),
                
                Room.builder()
                    .roomNumber("301")
                    .name("Family Suite")
                    .description("Large family room with separate living area")
                    .roomType(RoomType.FAMILY)
                    .status(RoomStatus.AVAILABLE)
                    .pricePerNight(new BigDecimal("1200000"))
                    .capacity(4)
                    .amenities("WiFi, AC, TV, Mini-fridge, Kitchenette, Balcony")
                    .build()
            };

            for (Room room : rooms) {
                roomRepository.save(room);
            }
            log.info("Sample rooms created");
        }
    }
}