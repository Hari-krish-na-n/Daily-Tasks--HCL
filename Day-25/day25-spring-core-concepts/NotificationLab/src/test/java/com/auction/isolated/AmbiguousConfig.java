package com.auction.isolated;

import com.auction.notification.sender.NotificationSender;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Isolated test configuration outside com.auction.notification so @ComponentScan does not pick it up.
 * Demonstrates Spring throwing NoUniqueBeanDefinitionException when two NotificationSender beans
 * exist without @Primary or @Qualifier.
 */
@Configuration
public class AmbiguousConfig {

    @Bean
    public NotificationSender firstSender() {
        return msg -> "FIRST: " + msg;
    }

    @Bean
    public NotificationSender secondSender() {
        return msg -> "SECOND: " + msg;
    }

    @Bean
    public ConsumerWithoutQualifier consumerWithoutQualifier(NotificationSender sender) {
        return new ConsumerWithoutQualifier(sender);
    }

    public static class ConsumerWithoutQualifier {
        private final NotificationSender sender;

        public ConsumerWithoutQualifier(NotificationSender sender) {
            this.sender = sender;
        }

        public NotificationSender getSender() {
            return sender;
        }
    }
}
