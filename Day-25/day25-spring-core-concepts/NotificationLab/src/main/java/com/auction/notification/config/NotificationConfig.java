package com.auction.notification.config;

import com.auction.notification.lifecycle.LifecycleDemoBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;

/**
 * Spring Java-based configuration combining:
 * 1. @ComponentScan to discover @Component, @Service, and @Repository beans automatically.
 * 2. @Bean to explicitly declare and configure LifecycleDemoBean with custom constructor arguments.
 */
@Configuration
@ComponentScan(basePackages = "com.auction.notification")
public class NotificationConfig {

    @Bean
    public LifecycleDemoBean lifecycleDemoBean() {
        return new LifecycleDemoBean("AuctionHub-Notification-Monitor");
    }
}
