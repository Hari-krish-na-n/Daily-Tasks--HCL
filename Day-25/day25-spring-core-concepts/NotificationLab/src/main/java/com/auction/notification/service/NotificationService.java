package com.auction.notification.service;

import com.auction.notification.repository.NotificationLogRepository;
import com.auction.notification.sender.NotificationSender;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Business service demonstrating strict Constructor Injection in Spring Core.
 *
 * Notice:
 * 1. No `new EmailNotificationSender()` or `new SmsNotificationSender()` inside this class.
 * 2. Zero field injection (@Autowired on fields) and zero setter injection.
 * 3. `defaultSender` has no @Qualifier, so Spring resolves ambiguity using @Primary (EmailNotificationSender).
 * 4. `urgentSmsSender` uses @Qualifier("smsSender"), overriding @Primary to inject SmsNotificationSender.
 */
@Service
public class NotificationService {

    private final NotificationSender defaultSender;
    private final NotificationSender urgentSmsSender;
    private final NotificationLogRepository logRepository;

    public NotificationService(
            NotificationSender defaultSender,
            @Qualifier("smsSender") NotificationSender urgentSmsSender,
            NotificationLogRepository logRepository) {
        this.defaultSender = Objects.requireNonNull(defaultSender, "defaultSender must not be null");
        this.urgentSmsSender = Objects.requireNonNull(urgentSmsSender, "urgentSmsSender must not be null");
        this.logRepository = Objects.requireNonNull(logRepository, "logRepository must not be null");
    }

    /**
     * Dispatches a standard auction alert using the @Primary NotificationSender candidate.
     */
    public String sendDefaultAlert(String message) {
        String result = defaultSender.sendNotification(message);
        logRepository.saveLog(result);
        return result;
    }

    /**
     * Dispatches an urgent alert using the @Qualifier("smsSender") candidate.
     */
    public String sendUrgentSmsAlert(String message) {
        String result = urgentSmsSender.sendNotification(message);
        logRepository.saveLog(result);
        return result;
    }

    public NotificationSender getDefaultSender() {
        return defaultSender;
    }

    public NotificationSender getUrgentSmsSender() {
        return urgentSmsSender;
    }

    public NotificationLogRepository getLogRepository() {
        return logRepository;
    }
}
