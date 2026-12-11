package com.smartserve;

import com.smartserve.restaurant.repository.RestaurantRepository;
import com.smartserve.user.repository.RoleRepository;
import org.mockito.Mockito;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

/**
 * Provides mock JPA repository beans when running the lightweight {@code test} profile
 * (which excludes DataSource and JPA auto-configuration to keep tests isolated from local MySQL).
 */
@Configuration
@Profile("test")
public class TestJpaMocksConfig {

    @Bean
    @ConditionalOnMissingBean(RestaurantRepository.class)
    public RestaurantRepository restaurantRepository() {
        return Mockito.mock(RestaurantRepository.class);
    }

    @Bean
    @ConditionalOnMissingBean(RoleRepository.class)
    public RoleRepository roleRepository() {
        return Mockito.mock(RoleRepository.class);
    }
}
