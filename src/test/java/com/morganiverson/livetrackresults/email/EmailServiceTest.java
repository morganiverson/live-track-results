package com.morganiverson.livetrackresults.email;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {
    private static final String TARGET_EMAIL = "target@mail.com";
    private static final String SUBJECT = "subject";
    private static final String EMAIL_BODY = "email-content";

    @Mock private JavaMailSender mailSender;
    @InjectMocks private EmailService emailService;
    @Captor private ArgumentCaptor<SimpleMailMessage> messageCaptor;

    @Test public void canSendEmail() throws Exception {
        assertThatNoException().isThrownBy(() -> {
            emailService.sendEmail(TARGET_EMAIL, SUBJECT, EMAIL_BODY);
        });
        verify(mailSender).send(messageCaptor.capture());
        final SimpleMailMessage message = messageCaptor.getValue();
        assertThat(message.getTo()).containsExactly(TARGET_EMAIL);
        assertThat(message.getSubject()).isEqualTo(SUBJECT);
        assertThat(message.getText()).isEqualTo(EMAIL_BODY);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    public void cannotSendEmailWithNullEmptyBlankValue(String body) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> emailService.sendEmail(TARGET_EMAIL, SUBJECT, body));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    public void cannotSendEmailWithNullEmptyBlankSubject(String subject) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> emailService.sendEmail(TARGET_EMAIL, subject, EMAIL_BODY));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    public void cannotSendEmailWithNullEmptyBlankTargetEmail(String emailAddress) {
        assertThatExceptionOfType(IllegalArgumentException.class)
                .isThrownBy(() -> emailService.sendEmail(emailAddress, SUBJECT, EMAIL_BODY));
    }
}
