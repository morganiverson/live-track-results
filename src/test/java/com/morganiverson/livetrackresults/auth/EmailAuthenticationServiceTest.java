package com.morganiverson.livetrackresults.auth;

import com.morganiverson.livetrackresults.email.EmailService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;
import java.util.regex.Pattern;

import static com.morganiverson.livetrackresults.auth.EmailAuthenticationService.EMAIL_AUTH_TOKEN_CACHE;
import static com.morganiverson.livetrackresults.auth.EmailAuthenticationService.VERIFICATION_EMAIL_SUBJECT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmailAuthenticationServiceTest {
    private static final String EMAIL_ADDRESS = "test@mail.com";
    private static final String USER_ID = UUID.randomUUID().toString();
    private static final int VERIFICATION_CODE_LENGTH = 9;

    private static final Pattern emailBodyPattern = Pattern.compile("Use the following verification code to complete your login\\/registration to Live Track Results Manager\\. Verification Code: (\\d\\{" + VERIFICATION_CODE_LENGTH + "})\";");

    @Captor private ArgumentCaptor<String> emailRecipientCaptor;
    @Captor private ArgumentCaptor<String> emailSubjectCaptor;
    @Captor private ArgumentCaptor<String> emailBodyCaptor;

    @Mock private CacheManager mockCacheManager;
    @Mock private Cache mockEmailTokenCache;
    @Mock private EmailService mockEmailService;
    @InjectMocks private EmailAuthenticationService emailAuthenticationService;

    @BeforeEach void setup() {
        ReflectionTestUtils.setField(emailAuthenticationService, "verificationCodeLength", VERIFICATION_CODE_LENGTH);
    }
    private void verifyEmailSent() {
        verify(mockEmailService).sendEmail(emailSubjectCaptor.capture(), emailBodyCaptor.capture(), emailRecipientCaptor.capture());

        assertThat(emailRecipientCaptor.getValue()).isEqualTo(EMAIL_ADDRESS);
        assertThat(emailSubjectCaptor.getValue()).isEqualTo(VERIFICATION_EMAIL_SUBJECT);
        final String emailBody = emailBodyCaptor.getValue();
        assertThat(emailBodyPattern.matcher(emailBody).find()).isTrue();
        assertThat(emailBodyPattern.matcher(emailBody).group(0)).hasSize(VERIFICATION_CODE_LENGTH);
    }

    private void mockCacheManagerGetCache(Cache cache) {
        when(mockCacheManager.getCache(EMAIL_AUTH_TOKEN_CACHE)).thenReturn(cache);
    }

    @Nested class SendEmailAuthenticationMessage {
        @Test public void canSendEmailAuthCodeWithEmailOnly() {
            mockCacheManagerGetCache(mockEmailTokenCache);
            emailAuthenticationService.sendEmailAuthenticationMessage(EMAIL_ADDRESS, null);
            verifyEmailSent();
        }
        @Test public void canSendEmailAuthCodeWithEmailAndUserId() {}
        @Test public void throwsExceptionWhenEmailNullBlankOrEmpty() {}
        @Test public void throwsExceptionWhenCacheNotFound() {}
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
