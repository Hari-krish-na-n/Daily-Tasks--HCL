package com.auction.notification.repository;

import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * In-memory persistence component demonstrating Spring's @Repository stereotype.
 * Records every notification dispatched through NotificationService.
 */
@Repository
public class NotificationLogRepository {

    private final List<String> sentLogs = new ArrayList<>();

    public void saveLog(String logEntry) {
        sentLogs.add(logEntry);
    }

    public List<String> findAllLogs() {
        return Collections.unmodifiableList(sentLogs);
    }

    public int count() {
        return sentLogs.size();
    }
}
