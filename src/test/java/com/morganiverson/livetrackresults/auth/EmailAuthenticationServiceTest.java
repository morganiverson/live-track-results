package com.morganiverson.livetrackresults.auth;

import com.morganiverson.livetrackresults.email.EmailService;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.junit.jupiter.SpringExtension;

@ExtendWith(MockitoExtension.class)
public class EmailAuthenticationServiceTest {
    @Mock private CacheManager mockCacheManager;
    @Mock private EmailService mockEmailService;
    @InjectMocks private EmailAuthenticationService emailAuthenticationService;

    @Nested class SendEmailAuthenticationMessage {
        @Test public void canSendEmailAuthCodeWithEmailOnly() {

        }
        @Test public void canSendEmailAuthCodeWithEmailAndUserId() {}
        @Test public void throwsExceptionWhenEmailNullBlankOrEmpty() {}

    }
    @Nested class VerifyEmailAuthenticationMessage {
        @Test public void canVerifyCachedValueWithEmailOnly() {

        }
        @Test public void canVerifyCachedValueWithEmailAndUserId() {}
        @Test public void throwsExceptionWhenCodeIsIncorrect() {}
        @Test public void throwsExceptionCacheDoesNotHaveValue() {}
        @Test public void throwsExceptionWhenEmailNullBlankOrEmpty() {}
        @Test public void throwsExceptionWhenCodeNullBlankOrEmpty() {}
    }
}
