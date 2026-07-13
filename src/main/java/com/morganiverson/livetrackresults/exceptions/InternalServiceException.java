package com.morganiverson.livetrackresults.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class InternalServiceException extends RuntimeException {
    public InternalServiceException(Throwable cause) {
        super(cause);
    }

    public InternalServiceException(String message) {
        super(message);
    }
}
