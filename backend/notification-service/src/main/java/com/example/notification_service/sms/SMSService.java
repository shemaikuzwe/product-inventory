package com.example.notification_service.sms;


import com.example.notification_service.notification.BaseNotification;
import com.example.notification_service.notification.dtos.BaseNotificationDto;
import org.springframework.stereotype.Service;

@Service
class SMSService implements BaseNotification {
    private final SMS sms;

    SMSService(SMS sms) {
        this.sms = sms;
    }

    @Override
    public boolean sendWelcomeNotification(BaseNotificationDto data) {
        boolean result = this.sms.sendSMS(new MessageRecipient(data.to(), data.name()), "Welcome to ecommerce.your gateway to endless possibles");
        return result;
    }
}
