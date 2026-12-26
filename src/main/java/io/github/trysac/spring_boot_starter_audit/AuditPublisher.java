package io.github.trysac.spring_boot_starter_audit;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Publishes audit events to the sink, applying masking and counting failures. */
public class AuditPublisher {

  private static final Logger logger = LoggerFactory.getLogger(AuditPublisher.class);
  private static final String MASKED = "***";

  private final AuditSink sink;
  private final ActorProvider actorProvider;
  private final AuditProperties properties;
  private final AtomicLong failures = new AtomicLong();

  /**
   * Creates a publisher with an empty mask.
   *
   * @param sink the audit sink
   * @param actorProvider the actor provider
   */
  public AuditPublisher(AuditSink sink, ActorProvider actorProvider) {
    this(sink, actorProvider, new AuditProperties());
  }

  /**
   * Creates a publisher with the given properties.
   *
   * @param sink the audit sink
   * @param actorProvider the actor provider
   * @param properties the audit properties
   */
  public AuditPublisher(AuditSink sink, ActorProvider actorProvider, AuditProperties properties) {
    this.sink = sink;
    this.actorProvider = actorProvider;
    this.properties = properties;
  }

  /**
   * Publishes an event to the sink, masking configured fields. Failures are counted and logged but
   * never propagated.
   *
   * @param event the event to publish
   */
  public void publish(AuditEvent event) {
    try {
      AuditEvent maskedEvent = applyMask(event);
      sink.publish(maskedEvent);
    } catch (Exception e) {
      failures.incrementAndGet();
      logger.error("audit sink failed", e);
    }
  }

  /**
   * Records a failure that occurred while auditing, counting it and logging it without rethrowing.
   *
   * @param error the failure
   */
  void recordFailure(Throwable error) {
    failures.incrementAndGet();
    logger.error("audit failed", error);
  }

  /**
   * Returns the number of sink failures.
   *
   * @return the failure count
   */
  public long failures() {
    return failures.get();
  }

  /**
   * Resolves the current actor.
   *
   * @return the actor name
   */
  public String getActor() {
    return actorProvider.getActor();
  }

  private static boolean isMasked(List<String> mask, String field) {
    return mask.stream().anyMatch(name -> name.equalsIgnoreCase(field));
  }

  private AuditEvent applyMask(AuditEvent event) {
    if (!(event instanceof EntityChanged entityChanged)) {
      return event;
    }
    List<String> mask = properties.getMask();
    if (mask == null || mask.isEmpty()) {
      return event;
    }
    List<FieldChange> changes =
        entityChanged.getChanges().stream()
            .map(
                change ->
                    isMasked(mask, change.getField())
                        ? new FieldChange(change.getField(), MASKED, MASKED)
                        : change)
            .toList();
    return new EntityChanged(
        entityChanged.getEntityClass(),
        entityChanged.getEntityId(),
        entityChanged.getChangeType(),
        changes,
        entityChanged.getActor());
  }
}
