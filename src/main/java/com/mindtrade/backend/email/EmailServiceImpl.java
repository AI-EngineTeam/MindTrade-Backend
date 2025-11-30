package com.mindtrade.backend.email;

import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService{

    private final JavaMailSender javaMailSender;
    @Value("${spring.mail.username}")
    String username;
    @Value("${spring.mail.password}")
    String password;
    @Value("${spring.mail.host}")
    String host;
    @Value("${spring.mail.port}")
    String port;

    @Async
    @Override
    public void sendEmail(String emailAddress, String subject, String body, List<Object> attachments) {
        try {
            MimeMessage mail = javaMailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mail, true, "UTF-8");
            helper.setFrom(username);
            helper.setSubject(subject);
            helper.setTo(emailAddress);
            helper.setText(body);
            javaMailSender.send(mail);
        } catch (Exception e) {
            log.error("Failed to send email:=> {} | Reason:=> {}", emailAddress, e.getMessage());
        }
    }
}
