package com.auction.notification.sender;

/**
 * Abstraction for sending auction notifications without tying services
 * to a specific delivery mechanism (loose coupling via dependency inversion).
 */
public interface NotificationSender {

    /**
     * Sends a notification message and returns the formatted delivery confirmation.
     *
     * @param message content to deliver
     * @return delivery summary describing which mechanism sent the message
     */
    String sendNotification(String message);
}
