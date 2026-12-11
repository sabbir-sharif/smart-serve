package com.smartserve.restaurant.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

/**
 * API response representation of a restaurant.
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RestaurantResponse {

    private Long id;
    private String name;
    private String address;
    private String timezone;
    private String queuePrefix;
    private boolean active;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
