package com.auction.notification.scope;

import org.springframework.beans.factory.config.ConfigurableBeanFactory;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Demonstrates Spring's default Singleton bean scope.
 * Only ONE shared instance is created per ApplicationContext container.
 */
@Component
@Scope(ConfigurableBeanFactory.SCOPE_SINGLETON)
public class SingletonDemoBean {

    private static final AtomicInteger INSTANCE_COUNTER = new AtomicInteger(0);
    private final int instanceNumber;

    public SingletonDemoBean() {
        this.instanceNumber = INSTANCE_COUNTER.incrementAndGet();
    }

    public int getInstanceNumber() {
        return instanceNumber;
    }
}
