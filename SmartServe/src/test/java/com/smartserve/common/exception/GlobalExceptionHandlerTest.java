package com.smartserve.common.exception;

import com.smartserve.common.response.ApiResponse;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Collections;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = GlobalExceptionHandlerTest.TestFoundationController.class)
@Import({GlobalExceptionHandler.class, GlobalExceptionHandlerTest.TestFoundationController.class})
@ActiveProfiles("test")
class GlobalExceptionHandlerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void returnsStandardSuccessEnvelope() throws Exception {
        mockMvc.perform(get("/test-foundation/ok"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Operation succeeded"))
                .andExpect(jsonPath("$.body").value("pong"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void handlesResourceNotFoundException() throws Exception {
        mockMvc.perform(get("/test-foundation/not-found"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Menu item 42 not found"))
                .andExpect(jsonPath("$.body").isEmpty())
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void handlesBadRequestException() throws Exception {
        mockMvc.perform(get("/test-foundation/bad-request"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Cart cannot be empty"));
    }

    @Test
    void handlesResourceAlreadyExistsException() throws Exception {
        mockMvc.perform(get("/test-foundation/conflict"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value("Email already registered"));
    }

    @Test
    void handlesUnauthorizedAndForbiddenExceptions() throws Exception {
        mockMvc.perform(get("/test-foundation/unauthorized"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.message").value("Authentication required"));

        mockMvc.perform(get("/test-foundation/forbidden"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.message").value("Insufficient permissions"));
    }

    @Test
    void handlesDtoValidationErrors() throws Exception {
        String invalidJson = """
                {
                  "name": "",
                  "email": "not-an-email",
                  "quantity": 0,
                  "discount": -1.50
                }
                """;

        mockMvc.perform(post("/test-foundation/validate-dto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.body.name").value("Name is required"))
                .andExpect(jsonPath("$.body.email").value("Email must be valid"))
                .andExpect(jsonPath("$.body.categoryId").value("Category ID is required"))
                .andExpect(jsonPath("$.body.quantity").value("Quantity must be positive"))
                .andExpect(jsonPath("$.body.discount").value("Discount must be zero or positive"))
                .andExpect(jsonPath("$.timestamp").isNotEmpty());
    }

    @Test
    void handlesSizeValidationErrorOnValidDto() throws Exception {
        String shortNameJson = """
                {
                  "name": "A",
                  "email": "user@smartserve.local",
                  "categoryId": 1,
                  "quantity": 2,
                  "discount": 0.00
                }
                """;

        mockMvc.perform(post("/test-foundation/validate-dto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(shortNameJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.body.name").value("Name must be between 2 and 50 characters"));
    }

    @Test
    void acceptsValidDtoAndReturnsStandardEnvelope() throws Exception {
        String validJson = """
                {
                  "name": "Burger",
                  "email": "user@smartserve.local",
                  "categoryId": 1,
                  "quantity": 2,
                  "discount": 0.00
                }
                """;

        mockMvc.perform(post("/test-foundation/validate-dto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(validJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value(200))
                .andExpect(jsonPath("$.message").value("Validated"))
                .andExpect(jsonPath("$.body").value("Burger"));
    }

    @Test
    void handlesMethodParameterValidationErrors() throws Exception {
        mockMvc.perform(get("/test-foundation/items/0"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.body.id").value("ID must be positive"));
    }

    @Test
    void handlesConstraintViolationException() throws Exception {
        mockMvc.perform(get("/test-foundation/constraint-violation"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Validation failed"));
    }

    @Test
    void handlesMissingRequestParameter() throws Exception {
        mockMvc.perform(get("/test-foundation/require-param"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Missing required request parameter: tableCode"));
    }

    @Test
    void handlesMalformedJsonBodyWithoutLeakingDetails() throws Exception {
        mockMvc.perform(post("/test-foundation/validate-dto")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value("Malformed or unreadable request body"));
    }

    @Test
    void handlesTypeMismatch() throws Exception {
        mockMvc.perform(get("/test-foundation/items/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(containsString("Invalid value for parameter 'id'")));
    }

    @Test
    void handlesUnexpectedExceptionWithoutExposingInternalMessage() throws Exception {
        mockMvc.perform(get("/test-foundation/unexpected"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.status").value(500))
                .andExpect(jsonPath("$.message").value("An unexpected internal error occurred"))
                .andExpect(jsonPath("$.message").value(not(containsString("SELECT * FROM"))))
                .andExpect(jsonPath("$.body").isEmpty());
    }

    @RestController
    @Validated
    @RequestMapping("/test-foundation")
    static class TestFoundationController {

        @GetMapping("/ok")
        public ApiResponse<String> ok() {
            return ApiResponse.success("Operation succeeded", "pong");
        }

        @GetMapping("/not-found")
        public ApiResponse<Void> notFound() {
            throw new ResourceNotFoundException("Menu item 42 not found");
        }

        @GetMapping("/bad-request")
        public ApiResponse<Void> badRequest() {
            throw new BadRequestException("Cart cannot be empty");
        }

        @GetMapping("/conflict")
        public ApiResponse<Void> conflict() {
            throw new ResourceAlreadyExistsException("Email already registered");
        }

        @GetMapping("/unauthorized")
        public ApiResponse<Void> unauthorized() {
            throw new UnauthorizedException("Authentication required");
        }

        @GetMapping("/forbidden")
        public ApiResponse<Void> forbidden() {
            throw new ForbiddenException("Insufficient permissions");
        }

        @PostMapping("/validate-dto")
        public ApiResponse<String> validateDto(@Valid @RequestBody TestValidationDto request) {
            return ApiResponse.success("Validated", request.getName());
        }

        @GetMapping("/items/{id}")
        public ApiResponse<Long> getItem(@PathVariable @Positive(message = "ID must be positive") Long id) {
            return ApiResponse.success("Found", id);
        }

        @GetMapping("/constraint-violation")
        public ApiResponse<Void> throwConstraintViolation() {
            throw new ConstraintViolationException("Invalid constraint", Collections.emptySet());
        }

        @GetMapping("/require-param")
        public ApiResponse<String> requireParam(@RequestParam String tableCode) {
            return ApiResponse.success("OK", tableCode);
        }

        @GetMapping("/unexpected")
        public ApiResponse<Void> unexpected() {
            throw new IllegalStateException("SELECT * FROM users failed with secret password");
        }
    }

    @Getter
    @Setter
    @NoArgsConstructor
    static class TestValidationDto {

        @NotBlank(message = "Name is required")
        @Size(min = 2, max = 50, message = "Name must be between 2 and 50 characters")
        private String name;

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        private String email;

        @NotNull(message = "Category ID is required")
        @Positive(message = "Category ID must be positive")
        private Long categoryId;

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be positive")
        private Integer quantity;

        @NotNull(message = "Discount is required")
        @PositiveOrZero(message = "Discount must be zero or positive")
        private BigDecimal discount;
    }
}
