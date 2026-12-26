package io.github.trysac.spring_boot_starter_audit;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import tools.jackson.databind.ObjectMapper;

/** Default sink that writes one JSON line per event to logger {@code audit}. */
public class DefaultAuditSink implements AuditSink {

  private static final Logger logger = LoggerFactory.getLogger("audit");

  private final ObjectMapper objectMapper;

  /**
   * Creates the sink with the given mapper.
   *
   * @param objectMapper the JSON mapper
   */
  public DefaultAuditSink(ObjectMapper objectMapper) {
    this.objectMapper = objectMapper;
  }

  @Override
  public void publish(AuditEvent event) {
    try {
      String json = objectMapper.writeValueAsString(event);
      logger.info(json);
    } catch (Exception e) {
      throw new IllegalStateException("Failed to serialize audit event", e);
    }
  }
}
