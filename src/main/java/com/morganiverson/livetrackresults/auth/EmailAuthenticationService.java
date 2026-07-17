package com.morganiverson.livetrackresults.auth;

import com.morganiverson.livetrackresults.email.EmailService;
import com.morganiverson.livetrackresults.exceptions.UnauthorizedAccessException;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.RandomStringUtils;
import org.apache.commons.lang3.StringUtils;
import org.hibernate.cache.CacheException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.util.Optional;

import static com.google.api.client.util.Preconditions.checkArgument;
import static com.morganiverson.livetrackresults.config.CacheConfig.generateCacheKey;

@Service
@Slf4j
public class EmailAuthenticationService {
    public static final String EMAIL_AUTH_TOKEN_CACHE = "EMAIL_AUTH_TOKEN_CACHE";
    public static final String VERIFICATION_EMAIL_SUBJECT = "Verification Code for Live Track Results Manager";
    public static final String VERIFICATION_EMAIL_BODY_TEMPLATE = "Use the following verification code to complete your login/registration to Live Track Results Manager. Verification Code: %s";

    @Value("${livetrackresults.verification.code.length:9}")
    private int verificationCodeLength;

    @Autowired private EmailService emailService;
    @Autowired private CacheManager cacheManager;

    public void sendEmailAuthenticationMessage(String targetEmail, String userId) {
        checkArgument(StringUtils.isNotBlank(targetEmail), "Email must be present");
        final String code = RandomStringUtils.secure().nextNumeric(verificationCodeLength);

        Optional.ofNullable(cacheManager.getCache(EMAIL_AUTH_TOKEN_CACHE))
                .ifPresentOrElse(cache -> cache.put(generateCacheKey(targetEmail, userId), code),
                        () -> { throw new CacheException(String.format("Cache [%s] not found",  EMAIL_AUTH_TOKEN_CACHE)); });

        emailService.sendEmail(VERIFICATION_EMAIL_SUBJECT, String.format(VERIFICATION_EMAIL_BODY_TEMPLATE, code), targetEmail);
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
