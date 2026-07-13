package com.morganiverson.livetrackresults.google_connection;

import com.morganiverson.livetrackresults.TestBase;
import com.morganiverson.livetrackresults.utils.JsonUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.*;
import static org.springframework.http.HttpStatus.OK;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

public class GoogleConnectionPropertiesIntegrationTest extends TestBase {
    private static final String OAUTH_REDIRECT_URL = "/google/oauth/redirect";
    private static final String AUTHORIZE_URL = "/google/connect";
    private static final String CONNECTIONS_URL = "/google/connections";
    private static final String CONNECTION_BY_ID_URL = "/google/connections/{id}";

    private static final String STATE_PARAM = "state";
    private static final String CODE_PARAM = "code";
    private static final String STATE_VALUE = "test-state-12345";
    private static final String CODE_VALUE = "test-code-67890";
    private static final String TOKEN_ENDPOINT_URL = "https://oauth2.googleapis.com/token";

    private static final String CONTENT_TYPE_JSON = MediaType.APPLICATION_JSON_VALUE;
    private static final String ACCESS_TOKEN = "test-access-token";
    private static final String REFRESH_TOKEN = "test-refresh-token";
    private static final String ID_TOKEN = "test-id-token";
    private static final int EXPIRES_IN_SECONDS = 3600;
    private static final String SCOPE = "openid email profile";
    private static final String TOKEN_TYPE = "Bearer";


    @AfterEach void cleanUp() {
        googleConnectionPropertiesRepository.deleteAll();
    }

    @Nested public class HandleOAuthRedirect {
        @Test public void canSaveConnectionPropertiesWhenStateAndCodeAreValid() throws Exception {
            // Arrange: Create mock token response from Google
            String mockTokenResponse = "{\"access_token\": \"" + ACCESS_TOKEN + "\", " +
                    "\"expires_in\": " + EXPIRES_IN_SECONDS + ", " +
                    "\"scope\": \"" + SCOPE + "\", " +
                    "\"token_type\": \"" + TOKEN_TYPE + "\", " +
                    "\"refresh_token\": \"" + REFRESH_TOKEN + "\", " +
                    "\"id_token\": \"" + ID_TOKEN + "\"}";

            JsonNode mockJsonNode = JsonUtils.createJsonNodeFromString(mockTokenResponse);
            stubHttpResponse(TOKEN_ENDPOINT_URL, HttpMethod.POST, OK, mockJsonNode);
            mockMvc.perform(get(AUTHORIZE_URL)).andExpect(status().isFound());
            MvcResult result = mockMvc.perform(get(OAUTH_REDIRECT_URL)
                    .param(STATE_PARAM, STATE_VALUE)
                    .param(CODE_PARAM, CODE_VALUE)
                    .contentType(CONTENT_TYPE_JSON)
                    .sessionAttr("state", STATE_VALUE))  // Manually set session attribute for verification
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(CONTENT_TYPE_JSON))
                    .andExpect(jsonPath("$.accessToken", is(ACCESS_TOKEN)))
                    .andExpect(jsonPath("$.expiresInSeconds", is(EXPIRES_IN_SECONDS)))
                    .andExpect(jsonPath("$.scope", is(SCOPE)))
                    .andExpect(jsonPath("$.tokenType", is(TOKEN_TYPE)))
                    .andReturn();

            // Assert: Verify data was saved to repository
            assertThat(result.getResponse().getStatus()).isEqualTo(200);
            assertThat(googleConnectionPropertiesRepository.findAll()).isNotEmpty();

            GoogleConnectionProperties savedConnection = googleConnectionPropertiesRepository.findAll().iterator().next();
            assertThat(savedConnection.getAccessToken()).isEqualTo(ACCESS_TOKEN);
            assertThat(savedConnection.getExpiresInSeconds()).isEqualTo(EXPIRES_IN_SECONDS);
            assertThat(savedConnection.getScope()).isEqualTo(SCOPE);
            assertThat(savedConnection.getRefreshToken()).isEqualTo(REFRESH_TOKEN);
        }

        @Test
        
        @SuppressWarnings("unchecked")
        void canReturnConnectionPropertiesWithNullRefreshTokenWhenNotProvided() throws Exception {
            // Arrange: Create mock token response without refresh token
            String mockTokenResponse = "{\"access_token\": \"" + ACCESS_TOKEN + "\", " +
                    "\"expires_in\": " + EXPIRES_IN_SECONDS + ", " +
                    "\"scope\": \"" + SCOPE + "\", " +
                    "\"token_type\": \"" + TOKEN_TYPE + "\", " +
                    "\"id_token\": \"" + ID_TOKEN + "\"}";

            JsonNode mockJsonNode = JsonUtils.createJsonNodeFromString(mockTokenResponse);
            stubHttpResponse(TOKEN_ENDPOINT_URL, HttpMethod.POST, OK, mockJsonNode);

            // Act & Assert
            mockMvc.perform(get(OAUTH_REDIRECT_URL)
                    .param(STATE_PARAM, STATE_VALUE)
                    .param(CODE_PARAM, CODE_VALUE)
                    .contentType(CONTENT_TYPE_JSON)
                    .sessionAttr("state", STATE_VALUE))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.refreshToken", nullValue()));

            // Verify data was saved
            GoogleConnectionProperties savedConnection = googleConnectionPropertiesRepository.findAll().iterator().next();
            assertThat(savedConnection.getRefreshToken()).isNull();
        }
    }

    @Nested public class InitiateAuthorization {
        @Test public void canRedirectToAuthorizationUrlWhenUrlIsGenerated() throws Exception {
            mockMvc.perform(get(AUTHORIZE_URL))
                    .andExpect(status().isFound())
                    .andDo(result -> assertThat(result.getResponse().getRedirectedUrl()).startsWith("https://accounts.google.com/o/oauth2/v2/auth?client_id=some-client&response_type=code&scope=openid email&redirect_uri=http://localhost:8080/oauth/redirect&state="));
        }
    }

    @Nested public class GetConnectionById {
        private static final String DIFFERENT_ACCESS_TOKEN = "different-token";
        private static final int DIFFERENT_EXPIRES_IN_SECONDS = 7200;

        @Test public void canReturnConnectionPropertiesWhenConnectionExists() throws Exception {
            GoogleConnectionProperties testConnection = GoogleConnectionProperties.builder()
                    .accessToken(ACCESS_TOKEN)
                    .expiresInSeconds(EXPIRES_IN_SECONDS)
                    .scope(SCOPE)
                    .tokenType(TOKEN_TYPE)
                    .refreshToken(REFRESH_TOKEN)
                    .idToken(ID_TOKEN)
                    .build();
            final String id = saveConnectionAndGetId(testConnection);
            // Act & Assert
            mockMvc.perform(get(CONNECTION_BY_ID_URL, id)
                    .contentType(CONTENT_TYPE_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(CONTENT_TYPE_JSON))
                    .andExpect(jsonPath("$.id", is(id)))
                    .andExpect(jsonPath("$.accessToken", is(ACCESS_TOKEN)))
                    .andExpect(jsonPath("$.expiresInSeconds", is(EXPIRES_IN_SECONDS)))
                    .andExpect(jsonPath("$.scope", is(SCOPE)));
        }

        @Test public void throwsNotFoundExceptionWhenConnectionDoesNotExist() throws Exception {
            mockMvc.perform(get(CONNECTION_BY_ID_URL, "non-existent-id"))
                    .andExpect(status().isNotFound());
        }

        @Test public void canReturnConnectionPropertiesForDifferentIds() throws Exception {
            final GoogleConnectionProperties differentConnection = GoogleConnectionProperties.builder()
                    .accessToken(DIFFERENT_ACCESS_TOKEN)
                    .expiresInSeconds(DIFFERENT_EXPIRES_IN_SECONDS)
                    .scope("openid")
                    .build();
            final String id = saveConnectionAndGetId(differentConnection);

            mockMvc.perform(get(CONNECTION_BY_ID_URL, id))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id", is(id)))
                    .andExpect(jsonPath("$.accessToken", is(DIFFERENT_ACCESS_TOKEN)))
                    .andExpect(jsonPath("$.expiresInSeconds", is(DIFFERENT_EXPIRES_IN_SECONDS)));
        }
    }

    @Nested public class GetAllConnections {
        @Test public void canReturnEmptyListWhenNoConnectionsExist() throws Exception {
            mockMvc.perform(get(CONNECTIONS_URL)
                    .contentType(CONTENT_TYPE_JSON))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(CONTENT_TYPE_JSON))
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test public void canReturnConnectionsWhenMultipleConnectionsExist() throws Exception {
            // Arrange: Save multiple connections to repository
            GoogleConnectionProperties connection1 = GoogleConnectionProperties.builder()
                    .accessToken(ACCESS_TOKEN)
                    .expiresInSeconds(EXPIRES_IN_SECONDS)
                    .scope("openid email")
                    .build();

            GoogleConnectionProperties connection2 = GoogleConnectionProperties.builder()
                    .accessToken(ACCESS_TOKEN)
                    .expiresInSeconds(EXPIRES_IN_SECONDS)
                    .scope("openid profile")
                    .build();

            GoogleConnectionProperties connection3 = GoogleConnectionProperties.builder()
                    .accessToken(ACCESS_TOKEN)
                    .expiresInSeconds(EXPIRES_IN_SECONDS)
                    .scope(SCOPE)
                    .build();
            final String id1 = saveConnectionAndGetId(connection1);
            final String id2 = saveConnectionAndGetId(connection2);
            final String id3 = saveConnectionAndGetId(connection3);

            // Act & Assert
            mockMvc.perform(get(CONNECTIONS_URL))
                    .andExpect(status().isOk())
                    .andExpect(content().contentType(CONTENT_TYPE_JSON))
                    .andExpect(jsonPath("$", hasSize(3)))
                    .andExpect(jsonPath("$[*].id", containsInAnyOrder(id1, id2, id3)))
                    .andExpect(jsonPath("$[*].scope", containsInAnyOrder("openid email", "openid profile", SCOPE)));
        }

        @Test public void canReturnSingleConnectionWhenOneConnectionExists() throws Exception {
            // Arrange: Save single connection to repository
            final GoogleConnectionProperties singleConnection = GoogleConnectionProperties.builder()
                    .accessToken(ACCESS_TOKEN)
                    .expiresInSeconds(EXPIRES_IN_SECONDS)
                    .scope("openid")
                    .build();
            final String id = saveConnectionAndGetId(singleConnection);

            // Act & Assert
            mockMvc.perform(get(CONNECTIONS_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(1)))
                    .andExpect(jsonPath("$[0].id", is(id)))
                    .andExpect(jsonPath("$[0].scope", is("openid")));
        }
    }

    private String saveConnectionAndGetId(GoogleConnectionProperties connection) {
        final GoogleConnectionProperties savedConnection = googleConnectionPropertiesRepository.save(connection);
        return savedConnection.getId();
    }
}



