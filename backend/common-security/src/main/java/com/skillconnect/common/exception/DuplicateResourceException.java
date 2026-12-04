package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when creating something that already exists, e.g. a duplicate enrollment (409). */
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
