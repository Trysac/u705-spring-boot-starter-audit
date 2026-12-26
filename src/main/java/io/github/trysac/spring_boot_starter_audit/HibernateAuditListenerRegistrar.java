package io.github.trysac.spring_boot_starter_audit;

import jakarta.persistence.EntityManagerFactory;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import org.hibernate.engine.spi.SessionFactoryImplementor;
import org.hibernate.event.service.spi.EventListenerRegistry;
import org.hibernate.event.spi.EventType;
import org.springframework.beans.factory.config.BeanPostProcessor;

/** Registers the Hibernate audit listener on the application's entity manager factory. */
public class HibernateAuditListenerRegistrar implements BeanPostProcessor {

  private final HibernateAuditListener listener;
  private final Set<EntityManagerFactory> registeredFactories =
      Collections.newSetFromMap(new IdentityHashMap<>());

  /**
   * Creates a registrar for the given listener.
   *
   * @param listener the Hibernate audit listener
   */
  public HibernateAuditListenerRegistrar(HibernateAuditListener listener) {
    this.listener = listener;
  }

  @Override
  public Object postProcessAfterInitialization(Object bean, String beanName) {
    if (bean instanceof EntityManagerFactory entityManagerFactory) {
      synchronized (registeredFactories) {
        if (registeredFactories.add(entityManagerFactory)) {
          SessionFactoryImplementor sessionFactory =
              entityManagerFactory.unwrap(SessionFactoryImplementor.class);
          EventListenerRegistry registry =
              sessionFactory.getServiceRegistry().getService(EventListenerRegistry.class);
          if (registry != null) {
            registry.getEventListenerGroup(EventType.POST_INSERT).appendListener(listener);
            registry.getEventListenerGroup(EventType.POST_UPDATE).appendListener(listener);
            registry.getEventListenerGroup(EventType.POST_DELETE).appendListener(listener);
          }
        }
      }
    }
    return bean;
  }
}
