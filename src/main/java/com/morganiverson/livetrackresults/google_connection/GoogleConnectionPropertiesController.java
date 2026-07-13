package com.morganiverson.livetrackresults.google_connection;

import com.morganiverson.livetrackresults.exceptions.InternalServiceException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/google")
public class GoogleConnectionPropertiesController {
    @Autowired
    GoogleConnectionPropertiesHandler googleConnectionPropertiesService;

    @GetMapping("/oauth/redirect")
    public ResponseEntity<GoogleConnectionProperties> handleOAuthRedirect(HttpServletRequest request,
                                                                          @RequestParam("state") final String state,
                                                                          @RequestParam("code") final String code) {
        final GoogleConnectionProperties connectionProperties = googleConnectionPropertiesService.handleOauthRedirect(request, state, code);
        return ResponseEntity.ok(connectionProperties);
    }

    @GetMapping("/connect")
    public void initiateAuthorization(HttpServletRequest request, HttpServletResponse response) {
        final String authorizationUrl = googleConnectionPropertiesService.getAuthorizationEndpointUrl(request);
        if (StringUtils.isBlank(authorizationUrl)) {
            throw new InternalServiceException("Unable to generate authorization url.");
        }
        try {
            response.sendRedirect(authorizationUrl);
        } catch (IOException e) {
            throw new InternalServiceException(e);
        }
    }

    @GetMapping("/connections/{id}")
    public ResponseEntity<GoogleConnectionProperties> getConnectionById(@PathVariable("id") final String id) {
        return ResponseEntity.ok(googleConnectionPropertiesService.getConnection(id));
    }

    @GetMapping("/connections")
    public ResponseEntity<List<GoogleConnection>> getAllConnections() {
        return ResponseEntity.ok(googleConnectionPropertiesService.getAllConnections());
    }
}
