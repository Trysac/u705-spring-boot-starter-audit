package io.github.trysac.spring_boot_starter_audit;

/** Sink for audit events. Implementations must be thread-safe. */
public interface AuditSink {

  /**
   * Publishes an audit event.
   *
   * @param event the event to publish
   */
  void publish(AuditEvent event);
}
