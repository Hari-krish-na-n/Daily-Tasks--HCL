package com.auction.notification.sender;

import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

/**
 * Email-based notification implementation marked @Primary so Spring selects it
 * by default whenever a consumer injects NotificationSender without @Qualifier.
 */
@Component("emailSender")
@Primary
public class EmailNotificationSender implements NotificationSender {

    @Override
    public String sendNotification(String message) {
        String formatted = "[EMAIL] Delivering notification via SMTP: " + message;
        System.out.println(formatted);
        return formatted;
    }
}
