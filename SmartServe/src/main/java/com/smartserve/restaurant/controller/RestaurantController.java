package com.smartserve.restaurant.controller;

import com.smartserve.common.response.ApiResponse;
import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;
import com.smartserve.restaurant.service.RestaurantService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST endpoints for creating, querying, updating, and toggling restaurants.
 */
@RestController
@RequestMapping("/api/v1/restaurants")
@RequiredArgsConstructor
public class RestaurantController {

    private final RestaurantService restaurantService;

    @PostMapping
    public ResponseEntity<ApiResponse<RestaurantResponse>> createRestaurant(
            @Valid @RequestBody RestaurantRequest request
    ) {
        RestaurantResponse created = restaurantService.createRestaurant(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("Restaurant created successfully", created));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> getRestaurantById(
            @PathVariable @Positive(message = "Restaurant ID must be positive") Long id
    ) {
        RestaurantResponse restaurant = restaurantService.getRestaurantById(id);
        return ResponseEntity.ok(ApiResponse.success("Restaurant retrieved successfully", restaurant));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<RestaurantResponse>>> getAllRestaurants() {
        List<RestaurantResponse> restaurants = restaurantService.getAllRestaurants();
        return ResponseEntity.ok(ApiResponse.success("Restaurants retrieved successfully", restaurants));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<RestaurantResponse>> updateRestaurant(
            @PathVariable @Positive(message = "Restaurant ID must be positive") Long id,
            @Valid @RequestBody RestaurantRequest request
    ) {
        RestaurantResponse updated = restaurantService.updateRestaurant(id, request);
        return ResponseEntity.ok(ApiResponse.success("Restaurant updated successfully", updated));
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<RestaurantResponse>> activateRestaurant(
            @PathVariable @Positive(message = "Restaurant ID must be positive") Long id
    ) {
        RestaurantResponse updated = restaurantService.activateRestaurant(id);
        return ResponseEntity.ok(ApiResponse.success("Restaurant activated successfully", updated));
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<RestaurantResponse>> deactivateRestaurant(
            @PathVariable @Positive(message = "Restaurant ID must be positive") Long id
    ) {
        RestaurantResponse updated = restaurantService.deactivateRestaurant(id);
        return ResponseEntity.ok(ApiResponse.success("Restaurant deactivated successfully", updated));
    }
}
