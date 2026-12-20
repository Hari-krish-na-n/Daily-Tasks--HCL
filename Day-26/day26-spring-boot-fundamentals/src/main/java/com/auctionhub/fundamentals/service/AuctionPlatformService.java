package com.auctionhub.fundamentals.service;

import com.auctionhub.fundamentals.config.AuctionHubProperties;
import com.auctionhub.fundamentals.config.ConditionalFeaturesConfig.AuditBannerProvider;
import com.auctionhub.fundamentals.dto.AuctionSettingsResponse;
import com.auctionhub.fundamentals.dto.AuctionSummaryDto;
import com.auctionhub.fundamentals.dto.WelcomeResponse;
import com.auctionhub.fundamentals.repository.AuctionSummaryRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;

/**
 * Service layer coordinating AuctionHub configuration metadata and sample auction summaries.
 * Uses constructor injection exclusively.
 */
@Service
public class AuctionPlatformService {

    private final AuctionHubProperties properties;
    private final AuctionSummaryRepository summaryRepository;
    private final Environment environment;
    private final ObjectProvider<AuditBannerProvider> auditBannerProvider;

    public AuctionPlatformService(
            AuctionHubProperties properties,
            AuctionSummaryRepository summaryRepository,
            Environment environment,
            ObjectProvider<AuditBannerProvider> auditBannerProvider) {
        this.properties = properties;
        this.summaryRepository = summaryRepository;
        this.environment = environment;
        this.auditBannerProvider = auditBannerProvider;
    }

    public WelcomeResponse getWelcomeDetails() {
        AuditBannerProvider bannerBean = auditBannerProvider.getIfAvailable();
        String bannerMessage = bannerBean != null
                ? bannerBean.getBanner()
                : "Conditional Audit Banner Disabled (auctionhub.features.audit-enabled=false)";

        return new WelcomeResponse(
                properties.getName(),
                properties.getDescription(),
                properties.getEnvironmentLabel(),
                resolveActiveProfiles(),
                properties.getMaxBidIncrement(),
                bannerMessage,
                Instant.now()
        );
    }

    public AuctionSettingsResponse getSettings() {
        return new AuctionSettingsResponse(
                properties.getName(),
                properties.getDescription(),
                properties.getMaxBidIncrement(),
                properties.getEnvironmentLabel(),
                properties.getFeatures().isAuditEnabled(),
                resolveActiveProfiles()
        );
    }

    public List<AuctionSummaryDto> getFeaturedAuctions() {
        return summaryRepository.findAll().stream()
                .map(entity -> new AuctionSummaryDto(
                        entity.getId(),
                        entity.getTitle(),
                        entity.getCategory(),
                        entity.getCurrentBid(),
                        entity.getStatus()
                ))
                .toList();
    }

    private List<String> resolveActiveProfiles() {
        String[] active = environment.getActiveProfiles();
        return active.length > 0 ? Arrays.asList(active) : List.of("default");
    }
}
