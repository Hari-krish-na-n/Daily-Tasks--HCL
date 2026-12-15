package com.auction.notification;

import com.auction.isolated.AmbiguousConfig;
import com.auction.notification.config.NotificationConfig;
import com.auction.notification.lifecycle.LifecycleDemoBean;
import com.auction.notification.repository.NotificationLogRepository;
import com.auction.notification.scope.PrototypeDemoBean;
import com.auction.notification.scope.SingletonDemoBean;
import com.auction.notification.sender.EmailNotificationSender;
import com.auction.notification.sender.NotificationSender;
import com.auction.notification.sender.SmsNotificationSender;
import com.auction.notification.service.NotificationService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.NoUniqueBeanDefinitionException;
import org.springframework.beans.factory.UnsatisfiedDependencyException;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.beans.factory.annotation.Autowired;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class NotificationLabTest {

    @Test
    @DisplayName("1. ApplicationContext starts and registers both NotificationSender implementations")
    void applicationContextRegistersBothSenders() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {
            Map<String, NotificationSender> senders = context.getBeansOfType(NotificationSender.class);
            assertEquals(2, senders.size());
            assertTrue(senders.containsKey("emailSender"));
            assertTrue(senders.containsKey("smsSender"));
        }
    }

    @Test
    @DisplayName("2. @Primary selects EmailNotificationSender when no @Qualifier is specified")
    void primaryAnnotationSelectsDefaultSender() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {
            NotificationService service = context.getBean(NotificationService.class);

            assertInstanceOf(EmailNotificationSender.class, service.getDefaultSender());
            String response = service.sendDefaultAlert("Bid placed");
            assertTrue(response.startsWith("[EMAIL]"));
        }
    }

    @Test
    @DisplayName("3. @Qualifier(\"smsSender\") overrides @Primary and selects SmsNotificationSender")
    void qualifierAnnotationOverridesPrimary() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {
            NotificationService service = context.getBean(NotificationService.class);

            assertInstanceOf(SmsNotificationSender.class, service.getUrgentSmsSender());
            String response = service.sendUrgentSmsAlert("Auction ending soon");
            assertTrue(response.startsWith("[SMS]"));
        }
    }

    @Test
    @DisplayName("4. Multiple candidates without @Primary or @Qualifier cause NoUniqueBeanDefinitionException")
    void ambiguousBeansWithoutPrimaryOrQualifierThrowException() {
        UnsatisfiedDependencyException ex = assertThrows(
                UnsatisfiedDependencyException.class,
                () -> new AnnotationConfigApplicationContext(AmbiguousConfig.class)
        );
        assertInstanceOf(NoUniqueBeanDefinitionException.class, ex.getCause());
    }

    @Test
    @DisplayName("5. Singleton scope returns identical object reference; Prototype returns distinct instances")
    void singletonAndPrototypeScopesBehaveCorrectly() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {
            SingletonDemoBean s1 = context.getBean(SingletonDemoBean.class);
            SingletonDemoBean s2 = context.getBean(SingletonDemoBean.class);

            assertSame(s1, s2, "Singleton beans must share the exact same instance reference");
            assertEquals(System.identityHashCode(s1), System.identityHashCode(s2));

            PrototypeDemoBean p1 = context.getBean(PrototypeDemoBean.class);
            PrototypeDemoBean p2 = context.getBean(PrototypeDemoBean.class);

            assertNotSame(p1, p2, "Prototype beans must be separate instances on each request");
            assertNotEquals(p1.getInstanceNumber(), p2.getInstanceNumber());
        }
    }

    @Test
    @DisplayName("6. @PostConstruct runs on startup and @PreDestroy runs when context closes")
    void lifecycleCallbacksExecuteOnStartupAndClose() {
        AnnotationConfigApplicationContext context =
                new AnnotationConfigApplicationContext(NotificationConfig.class);

        LifecycleDemoBean lifecycleBean = context.getBean(LifecycleDemoBean.class);
        assertTrue(lifecycleBean.isInitialized(), "@PostConstruct must run after bean creation");
        assertFalse(lifecycleBean.isDestroyed(), "@PreDestroy must not run before context.close()");

        context.close();

        assertTrue(lifecycleBean.isDestroyed(), "@PreDestroy must run when ApplicationContext closes");
        assertEquals(3, lifecycleBean.getLifecycleEvents().size());
    }

    @Test
    @DisplayName("7. NotificationService uses constructor injection exclusively (no field or setter @Autowired)")
    void verifyConstructorOnlyInjection() {
        for (Field field : NotificationService.class.getDeclaredFields()) {
            assertFalse(field.isAnnotationPresent(Autowired.class),
                    "Field injection must not be used on " + field.getName());
        }
        for (Method method : NotificationService.class.getDeclaredMethods()) {
            assertFalse(method.isAnnotationPresent(Autowired.class),
                    "Setter/method injection must not be used on " + method.getName());
        }
    }

    @Test
    @DisplayName("8. NotificationLogRepository records dispatches sent by NotificationService")
    void repositoryStoresSentNotifications() {
        try (AnnotationConfigApplicationContext context =
                     new AnnotationConfigApplicationContext(NotificationConfig.class)) {
            NotificationService service = context.getBean(NotificationService.class);
            NotificationLogRepository repository = context.getBean(NotificationLogRepository.class);

            service.sendDefaultAlert("Test Email");
            service.sendUrgentSmsAlert("Test SMS");

            assertEquals(2, repository.count());
        }
    }
}
