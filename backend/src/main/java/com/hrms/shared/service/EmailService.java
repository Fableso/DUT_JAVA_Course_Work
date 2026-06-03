package com.hrms.shared.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.mail.from}")
    private String fromAddress;

    @Value("${app.mail.base-url}")
    private String baseUrl;

    @Async
    public void sendWelcomeEmail(String toEmail, String fullName, String temporaryPassword) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromAddress);
            message.setTo(toEmail);
            message.setSubject("Welcome to HRMS — Your account has been created");
            message.setText(buildWelcomeText(fullName, toEmail, temporaryPassword));
            mailSender.send(message);
            log.info("Welcome email sent to {}", toEmail);
        } catch (MailException e) {
            log.error("Failed to send welcome email to {}: {}", toEmail, e.getMessage());
        }
    }

    private String buildWelcomeText(String fullName, String email, String temporaryPassword) {
        return """
                Hello %s,

                Your HRMS account has been created. You can log in using the credentials below:

                  Login URL : %s
                  Email     : %s
                  Password  : %s

                You will be required to change your password on first login.

                If you have any questions, please contact your HR department.

                Best regards,
                HRMS System
                """.formatted(fullName, baseUrl, email, temporaryPassword);
    }
}
