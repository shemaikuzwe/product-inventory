package com.example.notification_service.mail;

import com.example.notification_service.notification.BaseNotification;
import org.springframework.stereotype.Service;

@Service
public class MailerService implements BaseNotification {
    private  final Mailer mailer;

    MailerService(Mailer mailer) {
        this.mailer = mailer;
    }

    @Override
    public <MailData>  boolean sendNotification(MailData data) {
        return false;
    }
}

