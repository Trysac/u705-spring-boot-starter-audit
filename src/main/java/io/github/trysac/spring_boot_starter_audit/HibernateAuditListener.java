package io.github.trysac.spring_boot_starter_audit;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.event.spi.PostDeleteEvent;
import org.hibernate.event.spi.PostDeleteEventListener;
import org.hibernate.event.spi.PostInsertEvent;
import org.hibernate.event.spi.PostInsertEventListener;
import org.hibernate.event.spi.PostUpdateEvent;
import org.hibernate.event.spi.PostUpdateEventListener;
import org.hibernate.persister.entity.EntityPersister;
import org.hibernate.proxy.HibernateProxy;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/** Hibernate listener that publishes {@link EntityChanged} events on entity changes. */
public class HibernateAuditListener
    implements PostInsertEventListener, PostUpdateEventListener, PostDeleteEventListener {

  private final AuditPublisher publisher;

  /**
   * Creates a listener that publishes events to the given publisher.
   *
   * @param publisher the audit publisher
   */
  public HibernateAuditListener(AuditPublisher publisher) {
    this.publisher = publisher;
  }

  @Override
  public void onPostInsert(PostInsertEvent event) {
    handleEntityChange(event.getEntity(), event.getId(), EntityChanged.ChangeType.CREATED, null);
  }

  @Override
  public void onPostUpdate(PostUpdateEvent event) {
    int[] dirtyProperties = event.getDirtyProperties();
    if (dirtyProperties == null) {
      return;
    }
    Object[] oldState = event.getOldState();
    Object[] newState = event.getState();
    String[] propertyNames = event.getPersister().getPropertyNames();
    List<FieldChange> changes = new ArrayList<>();
    for (int index : dirtyProperties) {
      String field = propertyNames[index];
      Object oldValue = oldState[index];
      Object newValue = newState[index];
      changes.add(new FieldChange(field, oldValue, newValue));
    }
    handleEntityChange(event.getEntity(), event.getId(), EntityChanged.ChangeType.UPDATED, changes);
  }

  @Override
  public void onPostDelete(PostDeleteEvent event) {
    handleEntityChange(event.getEntity(), event.getId(), EntityChanged.ChangeType.DELETED, null);
  }

  private void handleEntityChange(
      Object entity, Object id, EntityChanged.ChangeType changeType, List<FieldChange> changes) {
    try {
      Class<?> type = resolveEntityClass(entity);
      if (type == null || !type.isAnnotationPresent(AuditedEntity.class)) {
        return;
      }
      String entityClass = type.getSimpleName();
      String entityId = String.valueOf(id);
      List<FieldChange> safeChanges = changes == null ? List.of() : List.copyOf(changes);
      String actor = publisher.getActor();
      if (actor == null) {
        actor = "anonymous";
      }
      EntityChanged event =
          new EntityChanged(entityClass, entityId, changeType, safeChanges, actor);
      publishEvent(event);
    } catch (Throwable t) {
      publisher.recordFailure(t);
    }
  }

  private static Class<?> resolveEntityClass(Object entity) {
    if (entity instanceof HibernateProxy proxy) {
      return proxy.getHibernateLazyInitializer().getPersistentClass();
    }
    return entity.getClass();
  }

  private void publishEvent(AuditEvent event) {
    if (TransactionSynchronizationManager.isSynchronizationActive()) {
      AuditTransactionSynchronization sync =
          (AuditTransactionSynchronization)
              TransactionSynchronizationManager.getSynchronizations().stream()
                  .filter(s -> s instanceof AuditTransactionSynchronization)
                  .findFirst()
                  .orElse(null);
      if (sync == null) {
        sync = new AuditTransactionSynchronization(publisher);
        TransactionSynchronizationManager.registerSynchronization(sync);
      }
      sync.addEvent(event);
    } else {
      publisher.publish(event);
    }
  }

  @Override
  public boolean requiresPostCommitHandling(EntityPersister persister) {
    return false;
  }
}
