package com.smartserve.restaurant.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.ZoneId;

/**
 * Request payload for creating or updating a restaurant.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantRequest {

    @NotBlank(message = "Restaurant name is required")
    @Size(max = 150, message = "Restaurant name must not exceed 150 characters")
    private String name;

    @Size(max = 255, message = "Address must not exceed 255 characters")
    private String address;

    @NotBlank(message = "Timezone is required")
    @Size(max = 50, message = "Timezone must not exceed 50 characters")
    private String timezone = "Asia/Dhaka";

    @NotBlank(message = "Queue prefix is required")
    @Size(max = 10, message = "Queue prefix must not exceed 10 characters")
    private String queuePrefix = "A";

    @AssertTrue(message = "Timezone must be a valid IANA time zone ID")
    public boolean isTimezoneValid() {
        if (timezone == null || timezone.isBlank()) {
            return true;
        }
        return ZoneId.getAvailableZoneIds().contains(timezone.trim());
    }
}
