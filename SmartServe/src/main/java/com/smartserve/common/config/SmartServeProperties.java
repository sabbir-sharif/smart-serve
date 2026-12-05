package com.smartserve.common.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.ZoneId;

/**
 * Strongly typed application-level configuration properties for SmartServe.
 */
@Getter
@Setter
@Validated
@ConfigurationProperties(prefix = "smartserve")
public class SmartServeProperties {

    @Valid
    private Restaurant restaurant = new Restaurant();

    /**
     * Default operational settings for the single-restaurant deployment.
     */
    @Getter
    @Setter
    public static class Restaurant {

        @NotBlank(message = "smartserve.restaurant.default-timezone must not be blank")
        private String defaultTimezone = "Asia/Dhaka";

        @NotBlank(message = "smartserve.restaurant.default-queue-prefix must not be blank")
        private String defaultQueuePrefix = "A";

        @AssertTrue(message = "smartserve.restaurant.default-timezone must be a valid IANA time zone ID")
        public boolean isDefaultTimezoneValid() {
            if (defaultTimezone == null || defaultTimezone.isBlank()) {
                return true; // @NotBlank handles blank/null reporting
            }
            return ZoneId.getAvailableZoneIds().contains(defaultTimezone);
        }
    }
}
