package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a request is syntactically valid but not allowed by business rules (400). */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
