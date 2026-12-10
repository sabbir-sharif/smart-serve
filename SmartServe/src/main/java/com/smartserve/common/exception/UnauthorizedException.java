package com.smartserve.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when authentication is missing, invalid, or expired (HTTP 401).
 */
public class UnauthorizedException extends ApiException {

    public UnauthorizedException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }

    public UnauthorizedException(String message, Throwable cause) {
        super(HttpStatus.UNAUTHORIZED, message, cause);
    }
}
