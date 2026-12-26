package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.json.JsonMapper;

class DefaultSinkTest {

  private final Logger auditLogger = (Logger) LoggerFactory.getLogger("audit");
  private final ListAppender<ILoggingEvent> appender = new ListAppender<>();

  @AfterEach
  void cleanUp() {
    auditLogger.detachAppender(appender);
  }

  @Test
  void writesJsonToAuditLogger() {
    appender.start();
    auditLogger.addAppender(appender);

    DefaultAuditSink sink = new DefaultAuditSink(JsonMapper.builder().findAndAddModules().build());
    EndpointCalled event =
        new EndpointCalled(
            "test", "GET", "/test", 200, 10, EndpointCalled.Outcome.SUCCESS, null, "actor");
    sink.publish(event);

    assertEquals(1, appender.list.size());
    String message = appender.list.get(0).getFormattedMessage();
    assertTrue(message.contains("\"type\":\"ENDPOINT_CALLED\""));
    assertTrue(message.contains("\"action\":\"test\""));
    assertTrue(message.contains("\"outcome\":\"SUCCESS\""));
  }
}
