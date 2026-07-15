package com.morganiverson.livetrackresults.auth;

import com.morganiverson.livetrackresults.email.EmailService;
import com.morganiverson.livetrackresults.exceptions.UnauthorizedAccessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.google.api.client.util.Preconditions.checkArgument;
import static com.morganiverson.livetrackresults.config.CacheConfig.generateCacheKey;
import static java.util.Objects.nonNull;

@Service
@Slf4j
public class EmailAuthenticationService {
    public  static final String EMAIL_AUTH_TOKEN_CACHE = "EMAIL_AUTH_TOKEN_CACHE";

    @Autowired private EmailService emailService;
    @Autowired private CacheManager cacheManager;

    public void sendEmailAuthenticationMessage(String targetEmail, String userId) {
        checkArgument(StringUtils.isNotBlank(targetEmail), "Email must be present");
        final String code = RandomStringUtils.secure().nextNumeric(9);
        final String emailSubject = "Verification Code for Live Track Results Manager";
        final String emailContent = "Use the following verification code to complete your login/registration to Live Track Results Manager. Verification Code: " + code;

        cacheManager.getCache(EMAIL_AUTH_TOKEN_CACHE)
                .put(generateCacheKey(targetEmail, userId), code);

        emailService.sendEmail(emailSubject, emailContent, targetEmail);
    }

    public void verifyEmailAuthenticationCode(String targetEmail, String userId, String code) {
        checkArgument(StringUtils.isNotBlank(targetEmail), "Email must be present");
        checkArgument(StringUtils.isNotBlank(code), "code must be provided");
        final String cacheKey = generateCacheKey(targetEmail, userId);

        final String cachedCode = Optional.ofNullable(cacheManager.getCache(cacheKey))
                .map(String::valueOf)
                .orElseThrow(() -> {
                    LOGGER.error("No Email Authorization Code found for email {} and user_id {}", targetEmail, userId);
                    return new UnauthorizedAccessException("Invalid Access Token Provided");
                });

        if (!cachedCode.equals(code)) {
            LOGGER.error("Incorrect Email Authorization Code provided for email {} and user_id {}", targetEmail, userId);
            throw new UnauthorizedAccessException("Invalid Access Token Provided");
        }
    }
}
