package com.skillconnect.common.exception;

import org.springframework.http.HttpStatus;

/** Thrown when a downstream microservice cannot be reached (503). */
public class ServiceUnavailableException extends ApiException {

    public ServiceUnavailableException(String message) {
        super(HttpStatus.SERVICE_UNAVAILABLE, message);
    }
}
