package com.example.notification_service.sms;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "spring.app.sms")
public record SmsConfig(
        String baseUrl,
        String token,
        String senderId
) {
}
