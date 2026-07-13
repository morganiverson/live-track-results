package com.morganiverson.livetrackresults.config;

import com.morganiverson.livetrackresults.rest.RestClient;
import org.springframework.boot.restclient.RestTemplateBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RestClientConfig {

    @Bean public RestClient restClient(RestTemplateBuilder restTemplateBuilder) {
        return new RestClient(restTemplateBuilder.build());
    }
}
