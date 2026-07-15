package com.morganiverson.livetrackresults.config;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

import static com.morganiverson.livetrackresults.auth.EmailAuthenticationService.EMAIL_AUTH_TOKEN_CACHE;

@Configuration
public class CacheConfig {
    private static final int FIVE_MINUTES_IN_SECONDS = 300;
    private static final String CACHE_KEY_DELIMITER = ":";

    @Bean public CacheManager cacheManager() {
        CaffeineCacheManager cacheManager = new CaffeineCacheManager();
        cacheManager.registerCustomCache(EMAIL_AUTH_TOKEN_CACHE, buildCache(FIVE_MINUTES_IN_SECONDS));
        return cacheManager;
    }

    private Cache<Object, Object> buildCache(int durationInSeconds) {
        return Caffeine.newBuilder()
                .expireAfterAccess(durationInSeconds, TimeUnit.SECONDS)
                .build();
    }

    public static String generateCacheKey(String... valuesInOrder) {
        return Arrays.stream(valuesInOrder)
                .filter(StringUtils::isNotBlank)
                .collect(Collectors.joining(CACHE_KEY_DELIMITER));
    }
}
