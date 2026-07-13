package com.morganiverson.livetrackresults;

import com.morganiverson.livetrackresults.google_connection.GoogleConnectionPropertiesRepository;
import com.morganiverson.livetrackresults.rest.RestClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.PropertySource;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestTemplate;
import tools.jackson.databind.JsonNode;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.when;

@AutoConfigureMockMvc
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource("classpath:application-test.properties")
public class TestBase {
    @Autowired protected MockMvc mockMvc;
    @Autowired protected GoogleConnectionPropertiesRepository googleConnectionPropertiesRepository;
    @MockitoSpyBean protected RestClient restClient;

    protected void stubHttpResponse(String url, HttpMethod method, HttpStatus responseStatus, JsonNode mockResponse) {
        doReturn(new ResponseEntity<>(mockResponse, responseStatus))
                .when(restClient).executeRequest(eq(url), eq(method), any(), any(), eq(JsonNode.class));
    }
}
