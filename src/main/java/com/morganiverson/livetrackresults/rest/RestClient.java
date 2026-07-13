package com.morganiverson.livetrackresults.rest;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

@AllArgsConstructor
@Slf4j
public class RestClient {
    private RestTemplate restTemplate;

    public <T, R> ResponseEntity<T> executeRequest(String url, HttpMethod httpMethod, R body, HttpHeaders headers, Class<T> responseType) {
        HttpEntity<Object> httpHeaders = new HttpEntity<>(body, headers);
        LOGGER.info("Executing Request {} {} with body {}", httpMethod, url, body);
        try {
            return restTemplate.exchange(url, httpMethod, httpHeaders, responseType);
        } catch (HttpClientErrorException e) {
            LOGGER.error("Request {} {} failed with error, ", httpMethod, url, e);
            throw e;
        }
    }
}
