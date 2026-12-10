package com.smartserve.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a client request violates business or input preconditions (HTTP 400).
 */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }

    public BadRequestException(String message, Throwable cause) {
        super(HttpStatus.BAD_REQUEST, message, cause);
    }
}
