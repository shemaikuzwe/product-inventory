package com.example.notification_service.notification;


import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Controller;

@Controller
class NotificationController {

    @RabbitListener(queues = "notifications")
    void  handle(){}
}
