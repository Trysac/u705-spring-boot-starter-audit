package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;

class AuditAutoConfigurationTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(AuditAutoConfiguration.class));

  @Test
  void createsAuditPublisherWhenEnabled() {
    contextRunner.run(
        context -> {
          AuditPublisher publisher = context.getBean(AuditPublisher.class);
          assertNotNull(publisher);
          assertInstanceOf(DefaultAuditSink.class, context.getBean(AuditSink.class));
          assertNotNull(context.getBean(AuditAspect.class));
          assertNotNull(context.getBean(HibernateAuditListener.class));
          assertEquals("anonymous", publisher.getActor());
        });
  }

  @Test
  void noAuditPublisherWhenDisabled() {
    contextRunner
        .withPropertyValues("audit.enabled=false")
        .run(
            context -> {
              assertNull(context.getBeanProvider(AuditPublisher.class).getIfAvailable());
              assertNull(context.getBeanProvider(AuditSink.class).getIfAvailable());
              assertNull(context.getBeanProvider(AuditAspect.class).getIfAvailable());
            });
  }
}
