package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a requested record does not exist (404). */
public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
