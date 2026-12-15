package com.auction.notification;

import com.auction.notification.config.NotificationConfig;
import com.auction.notification.lifecycle.LifecycleDemoBean;
import com.auction.notification.scope.PrototypeDemoBean;
import com.auction.notification.scope.SingletonDemoBean;
import com.auction.notification.service.NotificationService;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

/**
 * Standalone Spring Core runner demonstrating:
 * 1. ApplicationContext startup with Java @Configuration + @ComponentScan
 * 2. Constructor Injection with @Primary (default) vs @Qualifier("smsSender")
 * 3. Singleton vs Prototype bean scopes (identity hash code + == reference check)
 * 4. @PostConstruct initialization and @PreDestroy cleanup upon context.close()
 */
public class NotificationLabApplication {

    public static void main(String[] args) {
        System.out.println("=== 1. Starting Spring AnnotationConfigApplicationContext ===");
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(NotificationConfig.class);

        System.out.println("\n=== 2. Retrieving NotificationService Bean ===");
        NotificationService notificationService = context.getBean(NotificationService.class);
        System.out.println("Default Sender class (@Primary): "
                + notificationService.getDefaultSender().getClass().getSimpleName());
        System.out.println("Urgent Sender class (@Qualifier): "
                + notificationService.getUrgentSmsSender().getClass().getSimpleName());

        System.out.println("\n=== 3. Test 1: Sending Notification via @Primary ===");
        notificationService.sendDefaultAlert("Bid #401 placed on Vintage Pocket Watch for INR 45,000");

        System.out.println("\n=== 4. Test 2: Sending Notification via @Qualifier(\"smsSender\") ===");
        notificationService.sendUrgentSmsAlert("Auction #108 closing in 2 minutes! Current high bid: INR 92,000");

        System.out.println("\n=== 5. Verifying @Repository Audit Trail ===");
        System.out.println("Saved notification logs count: " + notificationService.getLogRepository().count());
        notificationService.getLogRepository().findAllLogs()
                .forEach(entry -> System.out.println("  Log -> " + entry));

        System.out.println("\n=== 6. Demonstrating Singleton vs Prototype Bean Scopes ===");
        SingletonDemoBean singleton1 = context.getBean(SingletonDemoBean.class);
        SingletonDemoBean singleton2 = context.getBean(SingletonDemoBean.class);
        System.out.println("Singleton 1 identityHashCode: " + System.identityHashCode(singleton1)
                + " | instance #" + singleton1.getInstanceNumber());
        System.out.println("Singleton 2 identityHashCode: " + System.identityHashCode(singleton2)
                + " | instance #" + singleton2.getInstanceNumber());
        System.out.println("singleton1 == singleton2 ? " + (singleton1 == singleton2));

        PrototypeDemoBean prototype1 = context.getBean(PrototypeDemoBean.class);
        PrototypeDemoBean prototype2 = context.getBean(PrototypeDemoBean.class);
        System.out.println("Prototype 1 identityHashCode: " + System.identityHashCode(prototype1)
                + " | instance #" + prototype1.getInstanceNumber());
        System.out.println("Prototype 2 identityHashCode: " + System.identityHashCode(prototype2)
                + " | instance #" + prototype2.getInstanceNumber());
        System.out.println("prototype1 == prototype2 ? " + (prototype1 == prototype2));

        System.out.println("\n=== 7. Checking LifecycleDemoBean State Before Close ===");
        LifecycleDemoBean lifecycleBean = context.getBean(LifecycleDemoBean.class);
        System.out.println("Initialized (@PostConstruct ran): " + lifecycleBean.isInitialized());
        System.out.println("Destroyed (@PreDestroy ran yet?): " + lifecycleBean.isDestroyed());

        System.out.println("\n=== 8. Closing ApplicationContext (triggers @PreDestroy) ===");
        context.close();
        System.out.println("Destroyed after context.close(): " + lifecycleBean.isDestroyed());
    }
}
