package io.github.trysac.spring_boot_starter_audit;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/** Auto-configuration for audit starter. */
@AutoConfiguration
@ConditionalOnProperty(
    prefix = "audit",
    name = "enabled",
    havingValue = "true",
    matchIfMissing = true)
@EnableConfigurationProperties(AuditProperties.class)
public class AuditAutoConfiguration {

  /** Creates the auto-configuration. */
  public AuditAutoConfiguration() {}

  /**
   * Provides the default actor provider when none is defined.
   *
   * @return the default actor provider
   */
  @Bean
  @ConditionalOnMissingBean
  public ActorProvider actorProvider() {
    return new DefaultActorProvider();
  }

  /**
   * Provides the default audit sink when none is defined.
   *
   * @param objectMapperProvider provider of an optional Jackson mapper
   * @return the default audit sink
   */
  @Bean
  @ConditionalOnMissingBean
  public AuditSink auditSink(ObjectProvider<ObjectMapper> objectMapperProvider) {
    ObjectMapper objectMapper =
        objectMapperProvider.getIfAvailable(() -> JsonMapper.builder().findAndAddModules().build());
    return new DefaultAuditSink(objectMapper);
  }

  /**
   * Provides the audit publisher.
   *
   * @param sink the audit sink
   * @param actorProvider the actor provider
   * @param properties the audit properties
   * @return the audit publisher
   */
  @Bean
  @ConditionalOnMissingBean
  public AuditPublisher auditPublisher(
      AuditSink sink, ActorProvider actorProvider, AuditProperties properties) {
    return new AuditPublisher(sink, actorProvider, properties);
  }

  /**
   * Provides the aspect that audits annotated endpoint methods.
   *
   * @param publisher the audit publisher
   * @return the audit aspect
   */
  @Bean
  public AuditAspect auditAspect(AuditPublisher publisher) {
    return new AuditAspect(publisher);
  }

  /**
   * Provides the Hibernate listener that audits entity changes.
   *
   * @param publisher the audit publisher
   * @return the Hibernate audit listener
   */
  @Bean
  public HibernateAuditListener hibernateAuditListener(AuditPublisher publisher) {
    return new HibernateAuditListener(publisher);
  }

  /**
   * Provides the bean post-processor that registers the Hibernate audit listener.
   *
   * @param listener the Hibernate audit listener
   * @return the bean post-processor
   */
  @Bean
  public BeanPostProcessor auditHibernateListenerRegistrar(HibernateAuditListener listener) {
    return new HibernateAuditListenerRegistrar(listener);
  }
}
