package io.github.trysac.spring_boot_starter_audit;

import java.util.List;
import java.util.Objects;

/** Event published when a JPA entity annotated with {@code @AuditedEntity} changes. */
public final class EntityChanged extends AuditEvent {

  /** Kind of entity change. */
  public enum ChangeType {
    /** The entity was inserted. */
    CREATED,
    /** The entity was updated. */
    UPDATED,
    /** The entity was deleted. */
    DELETED
  }

  private final String entityClass;
  private final String entityId;
  private final ChangeType changeType;
  private final List<FieldChange> changes;

  /**
   * Creates an entity change event.
   *
   * @param entityClass the simple class name of the entity
   * @param entityId the entity identifier as a string
   * @param changeType the kind of change
   * @param changes the changed fields
   * @param actor the actor associated with the change
   */
  public EntityChanged(
      String entityClass,
      String entityId,
      ChangeType changeType,
      List<FieldChange> changes,
      String actor) {
    super(Type.ENTITY_CHANGED, actor);
    this.entityClass = Objects.requireNonNull(entityClass, "entityClass");
    this.entityId = Objects.requireNonNull(entityId, "entityId");
    this.changeType = Objects.requireNonNull(changeType, "changeType");
    this.changes = List.copyOf(changes);
  }

  /**
   * Returns the simple class name of the entity.
   *
   * @return the entity class name
   */
  public String getEntityClass() {
    return entityClass;
  }

  /**
   * Returns the entity identifier as a string.
   *
   * @return the entity id
   */
  public String getEntityId() {
    return entityId;
  }

  /**
   * Returns the kind of change.
   *
   * @return the change type
   */
  public ChangeType getChangeType() {
    return changeType;
  }

  /**
   * Returns the changed fields.
   *
   * @return the changed fields
   */
  public List<FieldChange> getChanges() {
    return changes;
  }
}
