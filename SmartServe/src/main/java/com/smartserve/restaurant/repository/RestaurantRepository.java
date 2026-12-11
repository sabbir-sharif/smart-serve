package com.smartserve.restaurant.repository;

import com.smartserve.restaurant.entity.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Persistence gateway for {@link Restaurant} entities.
 */
public interface RestaurantRepository extends JpaRepository<Restaurant, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    List<Restaurant> findAllByOrderByIdAsc();
}
