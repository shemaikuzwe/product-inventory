package com.example.notification_service.mail;

import com.example.notification_service.notification.BaseNotification;
import com.example.notification_service.notification.dtos.BaseNotificationDto;
import jakarta.mail.MessagingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

@Service
public class MailerService implements BaseNotification {
    private static final Logger log = LoggerFactory.getLogger(MailerService.class);
    private final Mailer mailer;
    private final TemplateEngine templateEngine;

    MailerService(Mailer mailer, TemplateEngine templateEngine) {
        this.mailer = mailer;
        this.templateEngine = templateEngine;
    }

    @Override
    public boolean sendWelcomeNotification(BaseNotificationDto notificationDto) {
        log.info("Sending welcome email to {}", notificationDto.to());
        Context context = new Context();
        context.setVariable("name", notificationDto.name());
        String html = this.templateEngine.process("welcome", context);
        try {
            this.mailer.sendEMail(notificationDto.to(), "Welcome to ecommerce", html, java.util.Optional.empty());
            return true;
        } catch (MessagingException e) {
            log.error("Error sending email {}", e.getMessage());
            return false;
        }
    }
}



