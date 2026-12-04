package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown on a failed login attempt (401). */
public class InvalidCredentialsException extends ApiException {

    public InvalidCredentialsException(String message) {
        super(HttpStatus.UNAUTHORIZED, message);
    }
}
