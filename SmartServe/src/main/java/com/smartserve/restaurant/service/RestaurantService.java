package com.smartserve.restaurant.service;

import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;

import java.util.List;

/**
 * Business operations for managing restaurant configuration.
 */
public interface RestaurantService {

    RestaurantResponse createRestaurant(RestaurantRequest request);

    RestaurantResponse getRestaurantById(Long id);

    List<RestaurantResponse> getAllRestaurants();

    RestaurantResponse updateRestaurant(Long id, RestaurantRequest request);

    RestaurantResponse activateRestaurant(Long id);

    RestaurantResponse deactivateRestaurant(Long id);
}
