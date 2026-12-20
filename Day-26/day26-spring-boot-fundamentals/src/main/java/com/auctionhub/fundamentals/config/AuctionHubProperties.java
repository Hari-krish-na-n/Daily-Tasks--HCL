package com.auctionhub.fundamentals.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;

/**
 * Strongly typed externalized configuration bound from properties prefixed with "auctionhub"
 * in application.yml and active profile files (application-dev.yml, application-prod.yml).
 */
@ConfigurationProperties(prefix = "auctionhub")
public class AuctionHubProperties {

    private String name;
    private String description;
    private BigDecimal maxBidIncrement;
    private String environmentLabel = "default";
    private Features features = new Features();

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getMaxBidIncrement() {
        return maxBidIncrement;
    }

    public void setMaxBidIncrement(BigDecimal maxBidIncrement) {
        this.maxBidIncrement = maxBidIncrement;
    }

    public String getEnvironmentLabel() {
        return environmentLabel;
    }

    public void setEnvironmentLabel(String environmentLabel) {
        this.environmentLabel = environmentLabel;
    }

    public Features getFeatures() {
        return features;
    }

    public void setFeatures(Features features) {
        this.features = features;
    }

    public static class Features {
        private boolean auditEnabled = true;

        public boolean isAuditEnabled() {
            return auditEnabled;
        }

        public void setAuditEnabled(boolean auditEnabled) {
            this.auditEnabled = auditEnabled;
        }
    }
}
