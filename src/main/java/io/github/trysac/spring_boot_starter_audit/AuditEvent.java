package io.github.trysac.spring_boot_starter_audit;

import java.time.Instant;
import java.util.Objects;

/** Base class for all audit events. */
public abstract class AuditEvent {

  /** Type of audit event. */
  public enum Type {
    /** An endpoint annotated with {@link Audited} was called. */
    ENDPOINT_CALLED,
    /** A JPA entity annotated with {@link AuditedEntity} changed. */
    ENTITY_CHANGED
  }

  private final Type type;
  private final Instant timestamp;
  private final String actor;

  /**
   * Creates an event with the given type and actor.
   *
   * @param type the event type
   * @param actor the actor associated with the event
   */
  protected AuditEvent(Type type, String actor) {
    this.type = Objects.requireNonNull(type, "type");
    this.timestamp = Instant.now();
    this.actor = Objects.requireNonNull(actor, "actor");
  }

  /**
   * Returns the event type.
   *
   * @return the event type
   */
  public Type getType() {
    return type;
  }

  /**
   * Returns the instant when the event was created.
   *
   * @return the timestamp
   */
  public Instant getTimestamp() {
    return timestamp;
  }

  /**
   * Returns the actor associated with the event.
   *
   * @return the actor name
   */
  public String getActor() {
    return actor;
  }
}
