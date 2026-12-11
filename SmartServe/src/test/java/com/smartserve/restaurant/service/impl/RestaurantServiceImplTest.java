package com.smartserve.restaurant.service.impl;

import com.smartserve.common.exception.ResourceAlreadyExistsException;
import com.smartserve.common.exception.ResourceNotFoundException;
import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;
import com.smartserve.restaurant.entity.Restaurant;
import com.smartserve.restaurant.mapper.RestaurantMapper;
import com.smartserve.restaurant.repository.RestaurantRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RestaurantServiceImplTest {

    @Mock
    private RestaurantRepository restaurantRepository;

    private RestaurantServiceImpl restaurantService;

    @BeforeEach
    void setUp() {
        restaurantService = new RestaurantServiceImpl(restaurantRepository, new RestaurantMapper());
    }

    @Test
    void createRestaurantSavesNormalizedRestaurantAndReturnsResponse() {
        RestaurantRequest request = new RestaurantRequest("  SmartServe Bistro  ", "  Dhaka  ", "Asia/Dhaka", "A");
        when(restaurantRepository.existsByNameIgnoreCase("SmartServe Bistro")).thenReturn(false);
        when(restaurantRepository.save(any(Restaurant.class))).thenAnswer(invocation -> {
            Restaurant saved = invocation.getArgument(0);
            saved.setId(1L);
            return saved;
        });

        RestaurantResponse response = restaurantService.createRestaurant(request);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("SmartServe Bistro");
        assertThat(response.getAddress()).isEqualTo("Dhaka");
        assertThat(response.getTimezone()).isEqualTo("Asia/Dhaka");
        assertThat(response.getQueuePrefix()).isEqualTo("A");
        assertThat(response.isActive()).isTrue();
    }

    @Test
    void createRestaurantThrowsConflictOnDuplicateName() {
        RestaurantRequest request = new RestaurantRequest("SmartServe Bistro", "Dhaka", "Asia/Dhaka", "A");
        when(restaurantRepository.existsByNameIgnoreCase("SmartServe Bistro")).thenReturn(true);

        assertThatThrownBy(() -> restaurantService.createRestaurant(request))
                .isInstanceOf(ResourceAlreadyExistsException.class)
                .hasMessageContaining("SmartServe Bistro");

        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void getRestaurantByIdReturnsRestaurantWhenPresent() {
        Restaurant entity = sampleRestaurant(1L, "SmartServe Bistro", true);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(entity));

        RestaurantResponse response = restaurantService.getRestaurantById(1L);

        assertThat(response.getId()).isEqualTo(1L);
        assertThat(response.getName()).isEqualTo("SmartServe Bistro");
    }

    @Test
    void getRestaurantByIdThrowsNotFoundWhenMissing() {
        when(restaurantRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> restaurantService.getRestaurantById(99L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void getAllRestaurantsReturnsOrderedResponses() {
        when(restaurantRepository.findAllByOrderByIdAsc()).thenReturn(List.of(
                sampleRestaurant(1L, "Alpha", true),
                sampleRestaurant(2L, "Beta", false)
        ));

        List<RestaurantResponse> responses = restaurantService.getAllRestaurants();

        assertThat(responses).hasSize(2);
        assertThat(responses).extracting(RestaurantResponse::getName).containsExactly("Alpha", "Beta");
    }

    @Test
    void updateRestaurantUpdatesFieldsWhenNameIsUnique() {
        Restaurant existing = sampleRestaurant(1L, "Old Name", true);
        RestaurantRequest request = new RestaurantRequest("New Name", "Gulshan", "Asia/Dhaka", "B");
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.existsByNameIgnoreCaseAndIdNot("New Name", 1L)).thenReturn(false);
        when(restaurantRepository.save(existing)).thenReturn(existing);

        RestaurantResponse response = restaurantService.updateRestaurant(1L, request);

        assertThat(response.getName()).isEqualTo("New Name");
        assertThat(response.getAddress()).isEqualTo("Gulshan");
        assertThat(response.getQueuePrefix()).isEqualTo("B");
    }

    @Test
    void updateRestaurantThrowsConflictWhenNameBelongsToAnotherRestaurant() {
        Restaurant existing = sampleRestaurant(1L, "Old Name", true);
        RestaurantRequest request = new RestaurantRequest("Existing Other", "Dhaka", "Asia/Dhaka", "A");
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.existsByNameIgnoreCaseAndIdNot("Existing Other", 1L)).thenReturn(true);

        assertThatThrownBy(() -> restaurantService.updateRestaurant(1L, request))
                .isInstanceOf(ResourceAlreadyExistsException.class);

        verify(restaurantRepository, never()).save(any());
    }

    @Test
    void activateAndDeactivateToggleStatus() {
        Restaurant existing = sampleRestaurant(1L, "SmartServe Bistro", true);
        when(restaurantRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(restaurantRepository.save(existing)).thenReturn(existing);

        RestaurantResponse deactivated = restaurantService.deactivateRestaurant(1L);
        assertThat(deactivated.isActive()).isFalse();

        RestaurantResponse activated = restaurantService.activateRestaurant(1L);
        assertThat(activated.isActive()).isTrue();
    }

    private Restaurant sampleRestaurant(Long id, String name, boolean active) {
        Restaurant restaurant = new Restaurant();
        restaurant.setId(id);
        restaurant.setName(name);
        restaurant.setAddress("Dhaka");
        restaurant.setTimezone("Asia/Dhaka");
        restaurant.setQueuePrefix("A");
        restaurant.setActive(active);
        return restaurant;
    }
}
