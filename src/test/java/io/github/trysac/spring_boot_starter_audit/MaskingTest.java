package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class MaskingTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(AuditAutoConfiguration.class))
          .withUserConfiguration(TestConfig.class);

  @Test
  void masksConfiguredFields() {
    contextRunner
        .withPropertyValues("audit.mask=password,card")
        .run(
            context -> {
              AuditPublisher publisher = context.getBean(AuditPublisher.class);
              TestSink testSink = context.getBean(TestSink.class);
              EntityChanged event =
                  new EntityChanged(
                      "User",
                      "1",
                      EntityChanged.ChangeType.UPDATED,
                      List.of(
                          new FieldChange("password", "old", "new"),
                          new FieldChange("card", "123", "456"),
                          new FieldChange("name", "Alice", "Bob")),
                      "actor");
              publisher.publish(event);

              AuditEvent lastEvent = testSink.getLastEvent();
              assertNotNull(lastEvent);
              EntityChanged received = (EntityChanged) lastEvent;
              assertEquals(3, received.getChanges().size());
              assertEquals("***", received.getChanges().get(0).getOldValue());
              assertEquals("***", received.getChanges().get(0).getNewValue());
              assertEquals("***", received.getChanges().get(1).getOldValue());
              assertEquals("***", received.getChanges().get(1).getNewValue());
              assertEquals("Alice", received.getChanges().get(2).getOldValue());
              assertEquals("Bob", received.getChanges().get(2).getNewValue());
            });
  }

  @Test
  void masksFieldNamesIgnoringCase() {
    contextRunner
        .withPropertyValues("audit.mask=Password")
        .run(
            context -> {
              AuditPublisher publisher = context.getBean(AuditPublisher.class);
              TestSink testSink = context.getBean(TestSink.class);
              publisher.publish(
                  new EntityChanged(
                      "User",
                      "1",
                      EntityChanged.ChangeType.UPDATED,
                      List.of(new FieldChange("password", "old", "new")),
                      "actor"));

              EntityChanged received = (EntityChanged) testSink.getLastEvent();
              assertEquals("***", received.getChanges().get(0).getOldValue());
              assertEquals("***", received.getChanges().get(0).getNewValue());
            });
  }

  @Configuration(proxyBeanMethods = false)
  static class TestConfig {

    @Bean
    public TestSink testSink() {
      return new TestSink();
    }
  }

  static class TestSink implements AuditSink {

    private final AtomicReference<AuditEvent> lastEvent = new AtomicReference<>();

    @Override
    public void publish(AuditEvent event) {
      lastEvent.set(event);
    }

    public AuditEvent getLastEvent() {
      return lastEvent.get();
    }
  }
}
