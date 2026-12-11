package com.smartserve.restaurant.mapper;

import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;
import com.smartserve.restaurant.entity.Restaurant;
import org.springframework.stereotype.Component;

/**
 * Converts between {@link Restaurant} entities and restaurant API DTOs.
 */
@Component
public class RestaurantMapper {

    public Restaurant toEntity(RestaurantRequest request) {
        Restaurant restaurant = new Restaurant();
        applyRequest(restaurant, request);
        restaurant.setActive(true);
        return restaurant;
    }

    public void applyRequest(Restaurant restaurant, RestaurantRequest request) {
        restaurant.setName(request.getName().trim());
        restaurant.setAddress(request.getAddress() != null ? request.getAddress().trim() : null);
        restaurant.setTimezone(request.getTimezone().trim());
        restaurant.setQueuePrefix(request.getQueuePrefix().trim());
    }

    public RestaurantResponse toResponse(Restaurant restaurant) {
        return new RestaurantResponse(
                restaurant.getId(),
                restaurant.getName(),
                restaurant.getAddress(),
                restaurant.getTimezone(),
                restaurant.getQueuePrefix(),
                restaurant.isActive(),
                restaurant.getCreatedAt(),
                restaurant.getUpdatedAt()
        );
    }
}
