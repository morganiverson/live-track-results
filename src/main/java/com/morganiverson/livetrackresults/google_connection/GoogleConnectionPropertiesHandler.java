package com.morganiverson.livetrackresults.google_connection;

import com.morganiverson.livetrackresults.exceptions.FailedDependencyException;
import com.morganiverson.livetrackresults.exceptions.NotFoundException;
import com.morganiverson.livetrackresults.exceptions.UnauthorizedAccessException;
import com.morganiverson.livetrackresults.rest.RestClient;
import jakarta.annotation.PostConstruct;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import tools.jackson.databind.JsonNode;

import java.math.BigInteger;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.HashMap;
import java.util.List;
import java.util.stream.StreamSupport;

import static com.morganiverson.livetrackresults.google_connection.GoogleConnectionConstants.*;
import static java.util.Objects.isNull;

//Documentation: https://developers.google.com/identity/openid-connect/openid-connect#java
@Service
@Slf4j
public class GoogleConnectionPropertiesHandler {
    @Value("${google.oauth.client.id}")
    private String googleAppClientId;

    @Value("${google.oauth.client.secret}")
    private String googleAppClientSecret;

    @Value("${service.host:http://localhost:8080}")
    private String serviceHost;

    @Autowired private GoogleConnectionPropertiesRepository googleConnectionPropertiesRepository;
    @Autowired private RestClient restClient;

    public String getAuthorizationEndpointUrl(HttpServletRequest httpRequest) {
        final String state = generateStateValue();
        httpRequest.getSession().setAttribute(STATE, state);
        final String authEndpointUrl = getAuthorizationRequestUrl(state);
        LOGGER.info("Returning url: {}", authEndpointUrl);
        return authEndpointUrl;
    }

    public GoogleConnectionProperties handleOauthRedirect(HttpServletRequest request, String state, String code) {
        verifyStateParameterFromRequest(request, state);
        final JsonNode accessTokenResponse = fetchAccessToken(request, code);
        LOGGER.info("Response -> {}", accessTokenResponse.toPrettyString());
        final GoogleConnectionProperties connectionProperties = GoogleConnectionProperties.fromJsonNode(accessTokenResponse);
        LOGGER.info("GoogleConnectionProperties -> {}", connectionProperties);

        googleConnectionPropertiesRepository.save(connectionProperties);
        return connectionProperties;
    }

    public List<GoogleConnection> getAllConnections() {
        return StreamSupport.stream(googleConnectionPropertiesRepository.findAll().spliterator(), false)
                .map(GoogleConnection::fromGoogleConnectionProperties)
                .toList();
    }

    public GoogleConnectionProperties getConnection(String id) {
        return googleConnectionPropertiesRepository.findById(id).orElseThrow(NotFoundException::new);
    }

    private String getOAuth2RedirectUri() {
        return serviceHost + "/oauth/redirect";
    }

    private static void verifyStateParameterFromRequest(HttpServletRequest httpRequest, String stateFromRequest) {
        final String state = httpRequest.getParameter(STATE);
        if (isNull(state) || isNull(stateFromRequest) || !state.equals(stateFromRequest)) {
            LOGGER.error("Invalid state saved {} or provided {}", state, stateFromRequest);
            throw new UnauthorizedAccessException("The state provided is not valid");
        }
    }

    private JsonNode fetchAccessToken(HttpServletRequest request, String tempAuthorizationCode) {
//        final String accessTokenRequestUrl = getAccessTokenRequestUrl(tempAuthorizationCode);
        final MultiValueMap<String, String> requestBody = getAccessTokenRequestBody(tempAuthorizationCode);
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);
        ResponseEntity<JsonNode> responseEntity = restClient.executeRequest(TOKEN_ENDPOINT_URL, HttpMethod.POST, requestBody, headers, JsonNode.class);
        if (!responseEntity.getStatusCode().is2xxSuccessful() || isNull(responseEntity.getBody())) {
            throw new FailedDependencyException("Request to Google Auth Token Api Failed, " + responseEntity.getBody());
        }
        //{access_token:"", expires_in: "", id_token: "", scope: "", token_type: "", refresh_token: ""}
        return responseEntity.getBody();
    }

    private MultiValueMap<String, String> getAccessTokenRequestBody(String code) {
        MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
        params.add(CLIENT_ID, googleAppClientId);
        params.add(CLIENT_SECRET, googleAppClientSecret);
        params.add(REDIRECT_URI, getOAuth2RedirectUri());
        LOGGER.info("Authorization code: {} {}", code, URLDecoder.decode(code, StandardCharsets.UTF_8));
        params.add(CODE, code);
        params.add(GRANT_TYPE, "authorization_code");
        return params;
    }

    private String getAuthorizationRequestUrl(String state) {
        HashMap<String, String> params = new HashMap<>();
        params.put(CLIENT_ID, googleAppClientId);
        params.put(REDIRECT_URI, getOAuth2RedirectUri());
        params.put(STATE, state);

        return new StringSubstitutor(params).replace(AUTH_ENDPOINT_URL_TEMPLATE);
    }

    private String generateStateValue() {
        return new BigInteger(130, new SecureRandom()).toString(32);
    }
}
