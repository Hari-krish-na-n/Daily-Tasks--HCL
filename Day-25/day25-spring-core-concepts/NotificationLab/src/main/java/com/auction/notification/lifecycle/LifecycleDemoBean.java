package com.auction.notification.lifecycle;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Demonstrates Spring Bean Lifecycle callbacks using Jakarta annotations.
 * Registered explicitly via @Bean inside NotificationConfig (Java-based config).
 */
public class LifecycleDemoBean {

    private final String componentName;
    private final List<String> lifecycleEvents = new ArrayList<>();
    private boolean initialized;
    private boolean destroyed;

    public LifecycleDemoBean(String componentName) {
        this.componentName = componentName;
        String event = "[LIFECYCLE-CONSTRUCTOR] LifecycleDemoBean created for: " + componentName;
        lifecycleEvents.add(event);
        System.out.println(event);
    }

    /**
     * Executes automatically after bean instantiation and dependency injection complete.
     */
    @PostConstruct
    public void onInitialize() {
        this.initialized = true;
        String event = "[LIFECYCLE-@PostConstruct] Initializing resources for: " + componentName;
        lifecycleEvents.add(event);
        System.out.println(event);
    }

    /**
     * Executes automatically just before the ApplicationContext destroys this singleton bean.
     */
    @PreDestroy
    public void onDestroy() {
        this.destroyed = true;
        String event = "[LIFECYCLE-@PreDestroy] Cleaning up resources for: " + componentName;
        lifecycleEvents.add(event);
        System.out.println(event);
    }

    public String getComponentName() {
        return componentName;
    }

    public boolean isInitialized() {
        return initialized;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    public List<String> getLifecycleEvents() {
        return Collections.unmodifiableList(lifecycleEvents);
    }
}
