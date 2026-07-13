package com.morganiverson.livetrackresults.rest;

import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;

@Slf4j
@Aspect
@Component
public class RestClientAspect {
    @Around("execution(* com.morganiverson.livetrackresults.rest.RestClient.executeRequest(..)) & args(url, httpMethod, ..)")
    public void logAround(ProceedingJoinPoint joinPoint, String url, HttpMethod httpMethod) throws Throwable {
        LOGGER.info("Executing Request {} {}", httpMethod, url);
        ResponseEntity<Object> response = (ResponseEntity<Object>) joinPoint.proceed();
        LOGGER.info("Completed Request {} {} with status {} {}", httpMethod, url, response.getStatusCode().value(), HttpStatus.valueOf(response.getStatusCode().value()).name());
    }
}
