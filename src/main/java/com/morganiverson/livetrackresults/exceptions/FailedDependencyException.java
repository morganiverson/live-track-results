package com.morganiverson.livetrackresults.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FAILED_DEPENDENCY)
public class FailedDependencyException extends RuntimeException {
    public FailedDependencyException(Throwable cause) {
        super(cause);
    }

    public FailedDependencyException(String message) {
        super(message);
    }
}
