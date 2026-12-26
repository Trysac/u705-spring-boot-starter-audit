package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.aop.aspectj.annotation.AspectJProxyFactory;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

class EndpointAuditTest {

  private TestSink testSink;
  private MockMvc mockMvc;

  @BeforeEach
  void setUp() {
    testSink = new TestSink();
    AuditPublisher publisher = new AuditPublisher(testSink, new DefaultActorProvider());
    AspectJProxyFactory proxyFactory = new AspectJProxyFactory(new OrderController());
    proxyFactory.addAspect(new AuditAspect(publisher));
    OrderController controller = proxyFactory.getProxy();
    mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
  }

  @Test
  void successfulEndpointPublishesEvent() throws Exception {
    mockMvc.perform(get("/orders/123")).andExpect(status().isOk());

    AuditEvent event = testSink.getLastEvent();
    assertNotNull(event);
    assertEquals(AuditEvent.Type.ENDPOINT_CALLED, event.getType());
    assertInstanceOf(EndpointCalled.class, event);
    EndpointCalled endpointEvent = (EndpointCalled) event;
    assertEquals("order.create", endpointEvent.getAction());
    assertEquals("GET", endpointEvent.getHttpMethod());
    assertEquals("/orders/{id}", endpointEvent.getPath());
    assertEquals(200, endpointEvent.getStatus());
    assertTrue(endpointEvent.getDurationMs() >= 0);
    assertEquals(EndpointCalled.Outcome.SUCCESS, endpointEvent.getOutcome());
    assertNull(endpointEvent.getExceptionClass());
    assertEquals("anonymous", endpointEvent.getActor());
  }

  @Test
  void failingEndpointPublishesFailureAndRethrows() {
    Exception thrown = assertThrows(Exception.class, () -> mockMvc.perform(get("/fail")));
    Throwable actual = thrown;
    while (actual.getCause() != null) {
      actual = actual.getCause();
    }
    assertInstanceOf(IllegalStateException.class, actual);

    AuditEvent event = testSink.getLastEvent();
    assertNotNull(event);
    assertInstanceOf(EndpointCalled.class, event);
    EndpointCalled endpointEvent = (EndpointCalled) event;
    assertEquals("test.fail", endpointEvent.getAction());
    assertEquals(EndpointCalled.Outcome.FAILURE, endpointEvent.getOutcome());
    assertEquals("java.lang.IllegalStateException", endpointEvent.getExceptionClass());
    assertEquals(500, endpointEvent.getStatus());
  }

  @Test
  void auditFailureDoesNotBreakSuccessfulRequest() throws Exception {
    TestSink sink = new TestSink();
    ActorProvider failingActor =
        () -> {
          throw new IllegalStateException("actor boom");
        };
    AuditPublisher publisher = new AuditPublisher(sink, failingActor);
    AspectJProxyFactory proxyFactory = new AspectJProxyFactory(new OrderController());
    proxyFactory.addAspect(new AuditAspect(publisher));
    OrderController controller = proxyFactory.getProxy();
    MockMvc mvc = MockMvcBuilders.standaloneSetup(controller).build();

    mvc.perform(get("/orders/1")).andExpect(status().isOk());

    assertNull(sink.getLastEvent());
    assertEquals(1, publisher.failures());
  }

  static class TestSink implements AuditSink {

    private final AtomicReference<AuditEvent> lastEvent = new AtomicReference<>();

    @Override
    public void publish(AuditEvent event) {
      lastEvent.set(event);
    }

    public AuditEvent getLastEvent() {
      return lastEvent.get();
    }
  }

  @RestController
  public static class OrderController {

    @GetMapping("/orders/{id}")
    @Audited("order.create")
    public String getOrder(@PathVariable("id") String id) {
      return "Order " + id;
    }

    @GetMapping("/fail")
    @Audited("test.fail")
    public String fail() {
      throw new IllegalStateException("Boom");
    }
  }
}
