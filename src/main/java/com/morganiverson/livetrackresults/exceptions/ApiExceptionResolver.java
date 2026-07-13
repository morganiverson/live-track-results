package com.morganiverson.livetrackresults.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.Optional;

@RestControllerAdvice
@Slf4j
public class ApiExceptionResolver extends ResponseEntityExceptionHandler {
    @ExceptionHandler(Exception.class)
    public final ResponseEntity<ErrorResponse> generateErrorResponse(HttpServletRequest request, Exception e) {
        final HttpStatus status = getHttpStatus(e);

        ErrorResponse errorResponse =  ErrorResponse.builder()
                .status(status.getReasonPhrase())
                .statusCode(status.value())
                .message(e.getMessage())
                .build();
        LOGGER.error("Request to {} {} failed with status {} caused by, ", request.getMethod(), request.getRequestURI(), status.value(), e);
        return new ResponseEntity<>(errorResponse, status);
    }

    private HttpStatus getHttpStatus(Exception e) {
        return Optional.ofNullable(e.getClass().getAnnotation(ResponseStatus.class))
                .map(ResponseStatus::value)
                .orElse(HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
