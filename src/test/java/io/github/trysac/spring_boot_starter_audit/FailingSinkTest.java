package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;

class FailingSinkTest {

  @Test
  void failingSinkCountsFailureAndLogs() {
    AuditSink failingSink =
        event -> {
          throw new RuntimeException("sink failure");
        };
    AuditPublisher publisher = new AuditPublisher(failingSink, () -> "actor");

    Logger logger = (Logger) LoggerFactory.getLogger(AuditPublisher.class);
    ListAppender<ILoggingEvent> appender = new ListAppender<>();
    appender.start();
    logger.addAppender(appender);
    try {
      publisher.publish(
          new EndpointCalled(
              "test", "GET", "/test", 200, 0, EndpointCalled.Outcome.SUCCESS, null, "actor"));
    } finally {
      logger.detachAppender(appender);
    }

    assertEquals(1, publisher.failures());
    assertTrue(
        appender.list.stream()
            .anyMatch(event -> event.getFormattedMessage().contains("audit sink failed")));
  }
}
