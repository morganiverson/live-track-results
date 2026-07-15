package com.morganiverson.livetrackresults.email;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import static com.google.common.base.Preconditions.checkArgument;

@Service
@Slf4j
public class EmailService {
    //Ensuring this value is present.
    @Value("${spring.mail.password}")
    private String emailPassword;

    @Autowired private JavaMailSender mailSender;

    public void sendEmail(String to, String sub, String body) {
        checkArgument(StringUtils.isNotBlank(to), "Target email address must not be blank");
        checkArgument(StringUtils.isNotBlank(sub), "Subject line must not be blank");
        checkArgument(StringUtils.isNotBlank(body), "Email content must not be blank");
        SimpleMailMessage msg = new SimpleMailMessage();
        msg.setTo(to);
        msg.setSubject(sub);
        msg.setText(body);
        mailSender.send(msg);
    }
}
