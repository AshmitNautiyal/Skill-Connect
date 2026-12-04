package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a user tries to access another user's data (403). */
public class ForbiddenOperationException extends ApiException {

    public ForbiddenOperationException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
