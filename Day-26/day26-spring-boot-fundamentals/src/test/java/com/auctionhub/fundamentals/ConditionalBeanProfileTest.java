package com.auctionhub.fundamentals;

import com.auctionhub.fundamentals.config.ConditionalFeaturesConfig;
import com.auctionhub.fundamentals.config.ConditionalFeaturesConfig.AuditBannerProvider;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

import static org.assertj.core.api.Assertions.assertThat;

class ConditionalBeanProfileTest {

    private final WebApplicationContextRunner contextRunner = new WebApplicationContextRunner()
            .withUserConfiguration(ConditionalFeaturesConfig.class);

    @Test
    void auditBannerRegisteredByDefaultInWebContext() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(AuditBannerProvider.class);
        });
    }

    @Test
    void auditBannerDisabledWhenPropertyIsFalse() {
        contextRunner
                .withPropertyValues("auctionhub.features.audit-enabled=false")
                .run(context -> {
                    assertThat(context).doesNotHaveBean(AuditBannerProvider.class);
                });
    }
}
