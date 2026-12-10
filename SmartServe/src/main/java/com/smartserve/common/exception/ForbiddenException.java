package com.smartserve.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when an authenticated caller lacks permission for the requested action (HTTP 403).
 */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }

    public ForbiddenException(String message, Throwable cause) {
        super(HttpStatus.FORBIDDEN, message, cause);
    }
}
