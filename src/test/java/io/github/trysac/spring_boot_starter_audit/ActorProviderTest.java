package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class ActorProviderTest {

  private final ApplicationContextRunner contextRunner =
      new ApplicationContextRunner()
          .withConfiguration(AutoConfigurations.of(AuditAutoConfiguration.class));

  @Test
  void customActorProviderIsUsed() {
    contextRunner
        .withUserConfiguration(TestConfig.class)
        .run(
            context -> {
              AuditPublisher publisher = context.getBean(AuditPublisher.class);
              TestSink testSink = context.getBean(TestSink.class);
              assertEquals("test-user", publisher.getActor());
              publisher.publish(
                  new EndpointCalled(
                      "test",
                      "GET",
                      "/test",
                      200,
                      0,
                      EndpointCalled.Outcome.SUCCESS,
                      null,
                      publisher.getActor()));
              assertNotNull(testSink.getLastEvent());
              assertEquals("test-user", testSink.getLastEvent().getActor());
            });
  }

  @Test
  void defaultActorIsAnonymous() {
    contextRunner.run(
        context -> {
          AuditPublisher publisher = context.getBean(AuditPublisher.class);
          assertEquals("anonymous", publisher.getActor());
        });
    TestSink sink = new TestSink();
    AuditPublisher defaultPublisher = new AuditPublisher(sink, new DefaultActorProvider());
    assertEquals("anonymous", defaultPublisher.getActor());
    defaultPublisher.publish(
        new EndpointCalled(
            "test",
            "GET",
            "/test",
            200,
            0,
            EndpointCalled.Outcome.SUCCESS,
            null,
            defaultPublisher.getActor()));
    assertEquals("anonymous", sink.getLastEvent().getActor());
  }

  @Configuration(proxyBeanMethods = false)
  static class TestConfig {

    @Bean
    public ActorProvider actorProvider() {
      return () -> "test-user";
    }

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
