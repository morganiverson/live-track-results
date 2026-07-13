package com.morganiverson.livetrackresults.google_connection;

import jakarta.persistence.*;
import lombok.*;
import tools.jackson.databind.JsonNode;

import java.util.function.Function;

@Entity
@Builder(builderClassName = "Builder")
@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@ToString
public class GoogleConnectionProperties {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;

    @Column(name = "access_token", nullable = false, length = 2048)
    private String accessToken;

    @Column(name = "expires_in_seconds")
    private int expiresInSeconds;

    @Column
    private String scope;

    @Column(name = "token_type")
    private String tokenType;

    @Column(name = "refresh_token")
    private String refreshToken;

    @Column(name = "id_token", length = 2048)
    private String idToken;

    public static GoogleConnectionProperties fromJsonNode(JsonNode accessTokenResponse) {
        return GoogleConnectionProperties.builder()
                .accessToken(getRequiredProperty(accessTokenResponse, "access_token", JsonNode::asString))
                .expiresInSeconds(getRequiredProperty(accessTokenResponse, "expires_in", JsonNode::asInt))
                .scope(getRequiredProperty(accessTokenResponse, "scope", JsonNode::asString))
                .tokenType(getOptionalProperty(accessTokenResponse, "token_type", JsonNode::asString))
                .refreshToken(getOptionalProperty(accessTokenResponse, "refresh_token", JsonNode::asString))
                .idToken(getOptionalProperty(accessTokenResponse, "id_token", JsonNode::asString))
                .build();
    }

    private static <T> T getRequiredProperty(JsonNode source, String propertyName, Function<JsonNode, T> function) {
        return source.optional(propertyName).map(function).orElseThrow(() -> new IllegalArgumentException("Required property '" + propertyName + "' not found"));
    }

    private static <T> T getOptionalProperty(JsonNode source, String propertyName, Function<JsonNode, T> function) {
        return source.optional(propertyName).map(function).orElse(null);
    }
}
