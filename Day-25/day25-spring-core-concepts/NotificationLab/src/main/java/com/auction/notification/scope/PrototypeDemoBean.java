package com.auction.notification.scope;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates Spring's Prototype bean scope.
 * A brand-new object instance is created every time the container is asked for this bean.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_PROTOTYPE)
public class PrototypeDemoBean {

    private static final AtomicInteger INSTANCE_COUNTER = new AtomicInteger(0);
    private final int instanceNumber;

    public PrototypeDemoBean() {
        this.instanceNumber = INSTANCE_COUNTER.incrementAndGet();
    }

    public int getInstanceNumber() {
        return instanceNumber;
    }
}
