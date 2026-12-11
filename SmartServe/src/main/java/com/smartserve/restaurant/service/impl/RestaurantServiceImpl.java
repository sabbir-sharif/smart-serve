package com.smartserve.restaurant.service.impl;

import com.smartserve.common.exception.ResourceAlreadyExistsException;
import com.smartserve.common.exception.ResourceNotFoundException;
import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;
import com.smartserve.restaurant.entity.Restaurant;
import com.smartserve.restaurant.mapper.RestaurantMapper;
import com.smartserve.restaurant.repository.RestaurantRepository;
import com.smartserve.restaurant.service.RestaurantService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service implementation enforcing restaurant uniqueness, lifecycle state, and transaction boundaries.
 */
@Service
@RequiredArgsConstructor
public class RestaurantServiceImpl implements RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final RestaurantMapper restaurantMapper;

    @Override
    @Transactional
    public RestaurantResponse createRestaurant(RestaurantRequest request) {
        String normalizedName = request.getName().trim();
        if (restaurantRepository.existsByNameIgnoreCase(normalizedName)) {
            throw new ResourceAlreadyExistsException(
                    "Restaurant already exists with name: " + normalizedName
            );
        }

        Restaurant restaurant = restaurantMapper.toEntity(request);
        Restaurant saved = restaurantRepository.save(restaurant);
        return restaurantMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public RestaurantResponse getRestaurantById(Long id) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        return restaurantMapper.toResponse(restaurant);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RestaurantResponse> getAllRestaurants() {
        return restaurantRepository.findAllByOrderByIdAsc()
                .stream()
                .map(restaurantMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public RestaurantResponse updateRestaurant(Long id, RestaurantRequest request) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        String normalizedName = request.getName().trim();

        if (restaurantRepository.existsByNameIgnoreCaseAndIdNot(normalizedName, id)) {
            throw new ResourceAlreadyExistsException(
                    "Restaurant already exists with name: " + normalizedName
            );
        }

        restaurantMapper.applyRequest(restaurant, request);
        Restaurant updated = restaurantRepository.save(restaurant);
        return restaurantMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public RestaurantResponse activateRestaurant(Long id) {
        return updateActiveStatus(id, true);
    }

    @Override
    @Transactional
    public RestaurantResponse deactivateRestaurant(Long id) {
        return updateActiveStatus(id, false);
    }

    private RestaurantResponse updateActiveStatus(Long id, boolean active) {
        Restaurant restaurant = findRestaurantOrThrow(id);
        restaurant.setActive(active);
        Restaurant updated = restaurantRepository.save(restaurant);
        return restaurantMapper.toResponse(updated);
    }

    private Restaurant findRestaurantOrThrow(Long id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Restaurant not found with id: " + id));
    }
}
