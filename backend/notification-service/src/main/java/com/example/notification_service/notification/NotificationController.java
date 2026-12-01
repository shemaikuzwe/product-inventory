package com.example.notification_service.notification;


import com.example.notification_service.mail.MailerService;
import com.example.notification_service.notification.dtos.BaseNotificationDto;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Controller;

@Controller
class NotificationController {
    private final MailerService mailService;

    NotificationController(MailerService mailService) {
        this.mailService = mailService;
    }

    @RabbitListener(bindings = @QueueBinding(
            value = @Queue(value = "notifications", durable = "true"),
            exchange = @Exchange(value = "notifications", type = "topic", durable = "true"),
            key = "sendWelcomeNotification"
    ))
    void sendWelcomeNotification(BaseNotificationDto baseNotificationDto) {
        this.mailService.sendWelcomeNotification(baseNotificationDto);
    }
}
