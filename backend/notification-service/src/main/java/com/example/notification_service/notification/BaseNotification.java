package com.example.notification_service.notification;

import com.example.notification_service.notification.dtos.BaseNotificationDto;

public interface BaseNotification {
    boolean sendWelcomeNotification(BaseNotificationDto data);

}