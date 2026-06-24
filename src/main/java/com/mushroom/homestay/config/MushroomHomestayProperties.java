package com.mushroom.homestay.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Data
@Component
@ConfigurationProperties(prefix = "mushroom.homestay")
public class MushroomHomestayProperties {

    private Loyalty loyalty = new Loyalty();
    private Booking booking = new Booking();
    private File file = new File();

    @Data
    public static class Loyalty {
        private Integer pointsRate = 10000;
        private Integer pointsValue = 100;
    }

    @Data
    public static class Booking {
        private Integer maxGuestsPerRoom = 20;
        private Integer maxAdvanceBookingDays = 365;
        private Integer cancellationDeadlineHours = 24;
    }

    @Data
    public static class File {
        private String uploadDir = "uploads/";
        private String maxFileSize = "10MB";
        private List<String> allowedExtensions = List.of("jpg", "jpeg", "png", "gif", "webp");
    }
}