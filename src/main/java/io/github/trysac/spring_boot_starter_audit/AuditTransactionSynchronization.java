package io.github.trysac.spring_boot_starter_audit;

import java.util.ArrayList;
import java.util.List;
import org.springframework.transaction.support.TransactionSynchronization;

/** Holds audit events until transaction commit. */
public class AuditTransactionSynchronization implements TransactionSynchronization {

  private final AuditPublisher publisher;
  private final List<AuditEvent> events = new ArrayList<>();

  /**
   * Creates a synchronization that publishes to the given publisher after commit.
   *
   * @param publisher the audit publisher
   */
  public AuditTransactionSynchronization(AuditPublisher publisher) {
    this.publisher = publisher;
  }

  /**
   * Adds an event to be published after commit.
   *
   * @param event the event to publish
   */
  public void addEvent(AuditEvent event) {
    events.add(event);
  }

  @Override
  public void afterCommit() {
    for (AuditEvent event : events) {
      publisher.publish(event);
    }
  }

  @Override
  public void afterCompletion(int status) {
    events.clear();
  }
}
