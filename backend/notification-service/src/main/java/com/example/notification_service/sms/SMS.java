package com.example.notification_service.sms;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.regex.Pattern;

@Component
public class SMS {
    private final RestClient httpClient;
    private final Logger logger = LoggerFactory.getLogger(SMS.class);
    private final SmsConfig smsConfig;

    SMS(RestClient.Builder builder, SmsConfig smsConfig) {
        this.smsConfig = smsConfig;
        this.httpClient = builder.baseUrl(smsConfig.baseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + smsConfig.token())
                .build();
    }

    boolean sendSMS(MessageRecipient recipient, String message) {
        logger.info("Sending sms to {}", recipient.phoneNumber());
        String formattedPhoneNumber = this.formatPhoneNumber(recipient.phoneNumber());
        if (!this.isRwandanPhoneNumber(formattedPhoneNumber)) {
            logger.warn("Phone number {} not rwandan.SMS will not be sent", formattedPhoneNumber);
            return false;
        }
        try {
            Request req = new Request(recipient.phoneNumber(), message, smsConfig.senderId());
            var response = this.httpClient.post().uri("/sms").body(req).retrieve().toBodilessEntity();
            if (response.getStatusCode().is2xxSuccessful()) {
                return true;
            }
            logger.warn("SMS not sent sms api returned error");
            return false;
        } catch (Exception e) {
            logger.error("error: {}", e.getMessage());
            return false;
        }

    }

    private boolean isRwandanPhoneNumber(String phoneNumber) {
        String regex = "^\\+?(25)?0(\\s)?-?7(\\d){2}(\\s|-)?(\\d){3}(\\s|-)?(\\d){3}$";

        Pattern pattern = Pattern.compile(regex);
        var result = pattern.matcher(phoneNumber);
        return result.matches();
    }

    private String formatPhoneNumber(String phoneNumber) {
        if (phoneNumber.startsWith("250")) {
            return phoneNumber.replace("250", "+250");
        }
        if (phoneNumber.startsWith("0")) {
            return phoneNumber.replace("0", "+250");
        }
        return phoneNumber;
    }
}

record Request(
        String phoneNumber,
        String text,
        String sender
) {
}

record MessageRecipient(
        String phoneNumber,
        String name
) {
}

@ConfigurationProperties(prefix = "spring.app.sms")
record SmsConfig(
        String baseUrl,
        String token,
        String senderId
) {
}