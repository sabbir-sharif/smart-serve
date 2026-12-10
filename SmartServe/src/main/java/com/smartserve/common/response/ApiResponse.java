package com.smartserve.common.response;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.springframework.http.HttpStatus;

import java.time.Instant;

/**
 * Standard REST API response envelope used across SmartServe endpoints.
 *
 * @param <T> payload type carried in {@code body}
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {

    private int status;
    private String message;
    private T body;
    private Instant timestamp;

    public static <T> ApiResponse<T> success(String message, T body) {
        return success(HttpStatus.OK, message, body);
    }

    public static <T> ApiResponse<T> created(String message, T body) {
        return success(HttpStatus.CREATED, message, body);
    }

    public static <T> ApiResponse<T> success(HttpStatus status, String message, T body) {
        return new ApiResponse<>(status.value(), message, body, Instant.now());
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message) {
        return error(status, message, null);
    }

    public static <T> ApiResponse<T> error(HttpStatus status, String message, T body) {
        return new ApiResponse<>(status.value(), message, body, Instant.now());
    }
}
