package com.auction.notification.sender;

import org.springframework.stereotype.Component;

/**
 * SMS-based notification implementation registered under bean name "smsSender".
 * Selected explicitly via @Qualifier("smsSender") even though EmailNotificationSender is @Primary.
 */
@Component("smsSender")
public class SmsNotificationSender implements NotificationSender {

    @Override
    public String sendNotification(String message) {
        String formatted = "[SMS] Delivering notification via SMS Gateway: " + message;
        System.out.println(formatted);
        return formatted;
    }
}
