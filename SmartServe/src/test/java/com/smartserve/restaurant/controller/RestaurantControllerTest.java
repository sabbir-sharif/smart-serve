package com.smartserve.restaurant.controller;

import com.smartserve.common.exception.GlobalExceptionHandler;
import com.smartserve.common.exception.ResourceAlreadyExistsException;
import com.smartserve.common.exception.ResourceNotFoundException;
import com.smartserve.restaurant.dto.RestaurantRequest;
import com.smartserve.restaurant.dto.RestaurantResponse;
import com.smartserve.restaurant.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = RestaurantController.class)
@Import(GlobalExceptionHandler.class)
@ActiveProfiles("test")
class RestaurantControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private RestaurantService restaurantService;

    @Test
    void createRestaurantReturnsCreated() throws Exception {
        RestaurantResponse response = sampleResponse(1L, "SmartServe Bistro", true);
        when(restaurantService.createRestaurant(any(RestaurantRequest.class))).thenReturn(response);

        String body = """
                {
                  "name": "SmartServe Bistro",
                  "address": "Banani, Dhaka",
                  "timezone": "Asia/Dhaka",
                  "queuePrefix": "A"
                }
                """;

        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value(201))
                .andExpect(jsonPath("$.message").value("Restaurant created successfully"))
                .andExpect(jsonPath("$.body.id").value(1))
                .andExpect(jsonPath("$.body.name").value("SmartServe Bistro"))
                .andExpect(jsonPath("$.body.timezone").value("Asia/Dhaka"));
    }

    @Test
    void createRestaurantReturnsValidationErrorOnInvalidPayload() throws Exception {
        String invalidBody = """
                {
                  "name": "",
                  "timezone": "Invalid/Zone",
                  "queuePrefix": ""
                }
                """;

        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.body.name").value("Restaurant name is required"))
                .andExpect(jsonPath("$.body.queuePrefix").value("Queue prefix is required"))
                .andExpect(jsonPath("$.body.timezoneValid").value("Timezone must be a valid IANA time zone ID"));
    }

    @Test
    void createRestaurantReturnsConflictOnDuplicateName() throws Exception {
        when(restaurantService.createRestaurant(any(RestaurantRequest.class)))
                .thenThrow(new ResourceAlreadyExistsException("Restaurant already exists with name: SmartServe Bistro"));

        String body = """
                {
                  "name": "SmartServe Bistro",
                  "address": "Dhaka",
                  "timezone": "Asia/Dhaka",
                  "queuePrefix": "A"
                }
                """;

        mockMvc.perform(post("/api/v1/restaurants")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Restaurant already exists with name: SmartServe Bistro"));
    }

    @Test
    void getRestaurantByIdReturnsNotFoundWhenMissing() throws Exception {
        when(restaurantService.getRestaurantById(99L))
                .thenThrow(new ResourceNotFoundException("Restaurant not found with id: 99"));

        mockMvc.perform(get("/api/v1/restaurants/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Restaurant not found with id: 99"));
    }

    @Test
    void getRestaurantByIdRejectsNonPositiveId() throws Exception {
        mockMvc.perform(get("/api/v1/restaurants/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.id").value("Restaurant ID must be positive"));
    }

    @Test
    void getAllRestaurantsReturnsList() throws Exception {
        when(restaurantService.getAllRestaurants())
                .thenReturn(List.of(sampleResponse(1L, "SmartServe Bistro", true)));

        mockMvc.perform(get("/api/v1/restaurants"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.body[0].id").value(1))
                .andExpect(jsonPath("$.body[0].name").value("SmartServe Bistro"));
    }

    @Test
    void updateRestaurantAndToggleStatusReturnOk() throws Exception {
        RestaurantResponse updated = sampleResponse(1L, "Updated Bistro", true);
        when(restaurantService.updateRestaurant(eq(1L), any(RestaurantRequest.class))).thenReturn(updated);
        when(restaurantService.deactivateRestaurant(1L)).thenReturn(sampleResponse(1L, "Updated Bistro", false));
        when(restaurantService.activateRestaurant(1L)).thenReturn(updated);

        String body = """
                {
                  "name": "Updated Bistro",
                  "address": "Gulshan, Dhaka",
                  "timezone": "Asia/Dhaka",
                  "queuePrefix": "B"
                }
                """;

        mockMvc.perform(put("/api/v1/restaurants/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.name").value("Updated Bistro"));

        mockMvc.perform(patch("/api/v1/restaurants/1/deactivate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.active").value(false));

        mockMvc.perform(patch("/api/v1/restaurants/1/activate"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.body.active").value(true));
    }

    private RestaurantResponse sampleResponse(Long id, String name, boolean active) {
        LocalDateTime now = LocalDateTime.of(2026, 12, 11, 12, 0);
        return new RestaurantResponse(id, name, "Dhaka", "Asia/Dhaka", "A", active, now, now);
    }
}
