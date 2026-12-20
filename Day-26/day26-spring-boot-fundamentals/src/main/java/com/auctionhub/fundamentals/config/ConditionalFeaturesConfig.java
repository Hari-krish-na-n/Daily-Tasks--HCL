package com.auctionhub.fundamentals.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Demonstrates Spring Boot conditional auto-configuration annotations in practice:
 * - @ConditionalOnClass: registers a bean only when a target class exists on the classpath.
 * - @ConditionalOnProperty: toggles a bean based on application.yml flags.
 * - @ConditionalOnMissingBean: provides a default implementation only if no custom bean overrides it.
 */
@Configuration
public class ConditionalFeaturesConfig {

    /**
     * Created only when Spring's DispatcherServlet class is on the classpath
     * and auctionhub.features.audit-enabled=true (or omitted, since matchIfMissing=true).
     */
    @Bean
    @ConditionalOnClass(name = "org.springframework.web.servlet.DispatcherServlet")
    @ConditionalOnProperty(prefix = "auctionhub.features", name = "audit-enabled", havingValue = "true", matchIfMissing = true)
    @ConditionalOnMissingBean(AuditBannerProvider.class)
    public AuditBannerProvider defaultAuditBannerProvider() {
        return () -> "Conditional Audit Banner Active (registered via @ConditionalOnClass + @ConditionalOnProperty + @ConditionalOnMissingBean)";
    }

    @FunctionalInterface
    public interface AuditBannerProvider {
        String getBanner();
    }
}
