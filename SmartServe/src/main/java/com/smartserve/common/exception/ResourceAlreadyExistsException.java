package com.smartserve.common.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when attempting to create or modify a resource that conflicts with an existing record (HTTP 409).
 */
public class ResourceAlreadyExistsException extends ApiException {

    public ResourceAlreadyExistsException(String message) {
        super(HttpStatus.CONFLICT, message);
    }

    public ResourceAlreadyExistsException(String message, Throwable cause) {
        super(HttpStatus.CONFLICT, message, cause);
    }
}
