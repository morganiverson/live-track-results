package com.morganiverson.livetrackresults.google_connection;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
public class GoogleConnection {
    @JsonProperty
    private String id;
    @JsonProperty
    private String scope;

    public static GoogleConnection fromGoogleConnectionProperties(GoogleConnectionProperties properties) {
        return GoogleConnection.builder()
                .id(properties.getId())
                .scope(properties.getScope())
                .build();
    }
}
