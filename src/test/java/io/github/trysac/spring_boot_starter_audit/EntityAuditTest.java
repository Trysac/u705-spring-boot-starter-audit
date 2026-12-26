package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.Entity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

class EntityAuditTest {

  private AnnotationConfigApplicationContext context;
  private TestSink testSink;
  private EntityAuditOrderRepository orderRepository;
  private PlainEntityRepository plainEntityRepository;

  @BeforeEach
  void setUp() {
    context = new AnnotationConfigApplicationContext();
    context.register(TestApp.class);
    context.refresh();
    testSink = context.getBean(TestSink.class);
    orderRepository = context.getBean(EntityAuditOrderRepository.class);
    plainEntityRepository = context.getBean(PlainEntityRepository.class);
  }

  @AfterEach
  void tearDown() {
    context.close();
  }

  @Test
  void entityChangesAreAudited() {
    Order order = new Order("item1", 10);
    orderRepository.save(order);
    order.setAmount(20);
    orderRepository.save(order);
    orderRepository.delete(order);

    List<AuditEvent> events = testSink.getEvents();
    assertEquals(3, events.size());

    EntityChanged created = (EntityChanged) events.get(0);
    assertEquals(EntityChanged.ChangeType.CREATED, created.getChangeType());
    assertEquals(String.valueOf(order.getId()), created.getEntityId());
    assertEquals("Order", created.getEntityClass());
    assertEquals(0, created.getChanges().size());

    EntityChanged updated = (EntityChanged) events.get(1);
    assertEquals(EntityChanged.ChangeType.UPDATED, updated.getChangeType());
    assertEquals(1, updated.getChanges().size());
    FieldChange change = updated.getChanges().get(0);
    assertEquals("amount", change.getField());
    assertEquals(10, change.getOldValue());
    assertEquals(20, change.getNewValue());

    EntityChanged deleted = (EntityChanged) events.get(2);
    assertEquals(EntityChanged.ChangeType.DELETED, deleted.getChangeType());
    assertEquals(String.valueOf(order.getId()), deleted.getEntityId());
  }

  @Test
  void deletingThroughAProxyIsAudited() {
    Order order = orderRepository.save(new Order("item", 10));
    Long id = order.getId();

    EntityManagerFactory entityManagerFactory = context.getBean(EntityManagerFactory.class);
    EntityManager entityManager = entityManagerFactory.createEntityManager();
    try {
      entityManager.getTransaction().begin();
      Order reference = entityManager.getReference(Order.class, id);
      entityManager.remove(reference);
      entityManager.getTransaction().commit();
    } finally {
      entityManager.close();
    }

    EntityChanged deleted =
        testSink.getEvents().stream()
            .map(EntityChanged.class::cast)
            .filter(event -> event.getChangeType() == EntityChanged.ChangeType.DELETED)
            .findFirst()
            .orElseThrow();
    assertEquals("Order", deleted.getEntityClass());
    assertEquals(String.valueOf(id), deleted.getEntityId());
  }

  @Test
  void nonAuditedEntityProducesNoEvent() {
    plainEntityRepository.save(new PlainEntity());
    assertEquals(0, testSink.getEvents().size());
  }

  @Configuration(proxyBeanMethods = false)
  static class TestConfig {

    @Bean
    public TestSink testSink() {
      return new TestSink();
    }
  }

  static class TestSink implements AuditSink {

    private final List<AuditEvent> events = new CopyOnWriteArrayList<>();

    @Override
    public void publish(AuditEvent event) {
      events.add(event);
    }

    public List<AuditEvent> getEvents() {
      return events;
    }
  }

  @Configuration(proxyBeanMethods = false)
  @EnableAutoConfiguration
  @EnableJpaRepositories(considerNestedRepositories = true)
  @Import(TestConfig.class)
  static class TestApp {}

  @Entity(name = "EntityAuditOrder")
  @AuditedEntity
  public static class Order {

    @Id @GeneratedValue private Long id;
    private String item;
    private int amount;

    public Order() {}

    public Order(String item, int amount) {
      this.item = item;
      this.amount = amount;
    }

    public Long getId() {
      return id;
    }

    public int getAmount() {
      return amount;
    }

    public String getItem() {
      return item;
    }

    public void setAmount(int amount) {
      this.amount = amount;
    }
  }

  @Entity(name = "PlainEntity")
  public static class PlainEntity {

    @Id @GeneratedValue private Long id;

    public PlainEntity() {}

    public Long getId() {
      return id;
    }
  }

  public interface EntityAuditOrderRepository extends JpaRepository<Order, Long> {}

  public interface PlainEntityRepository extends JpaRepository<PlainEntity, Long> {}
}
