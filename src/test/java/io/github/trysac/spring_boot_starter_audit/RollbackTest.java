package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import java.util.concurrent.atomic.AtomicInteger;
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
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

class RollbackTest {

  private AnnotationConfigApplicationContext context;
  private TestSink testSink;
  private RollbackOrderRepository orderRepository;
  private PlatformTransactionManager transactionManager;

  @BeforeEach
  void setUp() {
    context = new AnnotationConfigApplicationContext();
    context.register(TestApp.class);
    context.refresh();
    testSink = context.getBean(TestSink.class);
    orderRepository = context.getBean(RollbackOrderRepository.class);
    transactionManager = context.getBean(PlatformTransactionManager.class);
  }

  @AfterEach
  void tearDown() {
    context.close();
  }

  @Test
  void rolledBackTransactionSendsNoEvents() {
    TransactionTemplate template = new TransactionTemplate(transactionManager);
    template.execute(
        status -> {
          orderRepository.save(new Order("item"));
          status.setRollbackOnly();
          return null;
        });
    assertEquals(0, testSink.getEventCount());
  }

  @Configuration(proxyBeanMethods = false)
  static class TestConfig {

    @Bean
    public TestSink testSink() {
      return new TestSink();
    }
  }

  static class TestSink implements AuditSink {

    private final AtomicInteger eventCount = new AtomicInteger();

    @Override
    public void publish(AuditEvent event) {
      eventCount.incrementAndGet();
    }

    public int getEventCount() {
      return eventCount.get();
    }
  }

  @Configuration(proxyBeanMethods = false)
  @EnableAutoConfiguration
  @EnableJpaRepositories(considerNestedRepositories = true)
  @Import(TestConfig.class)
  static class TestApp {}

  @Entity(name = "RollbackOrder")
  @AuditedEntity
  public static class Order {

    @Id @GeneratedValue private Long id;
    private String item;

    public Order() {}

    public Order(String item) {
      this.item = item;
    }

    public String getItem() {
      return item;
    }

    public Long getId() {
      return id;
    }
  }

  public interface RollbackOrderRepository extends JpaRepository<Order, Long> {}
}
