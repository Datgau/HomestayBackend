package com.mushroom.homestay.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
class ConfigurationPropertiesTest {

    @Autowired
    private CorsProperties corsProperties;

    @Autowired
    private MushroomHomestayProperties mushroomProperties;

    @Test
    void corsPropertiesShouldBeLoaded() {
        assertThat(corsProperties).isNotNull();
        assertThat(corsProperties.getAllowedOrigins()).isNotEmpty();
        assertThat(corsProperties.getAllowedMethods()).isNotEmpty();
        assertThat(corsProperties.getAllowedHeaders()).isEqualTo("*");
        assertThat(corsProperties.isAllowCredentials()).isTrue();
        assertThat(corsProperties.getMaxAge()).isEqualTo(3600);
    }

    @Test
    void mushroomPropertiesShouldBeLoaded() {
        assertThat(mushroomProperties).isNotNull();
        assertThat(mushroomProperties.getLoyalty()).isNotNull();
        assertThat(mushroomProperties.getLoyalty().getPointsRate()).isEqualTo(10000);
        assertThat(mushroomProperties.getLoyalty().getPointsValue()).isEqualTo(100);
    }
}