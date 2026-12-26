package io.github.trysac.spring_boot_starter_audit;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import org.springframework.web.servlet.HandlerMapping;

/** Aspect that audits calls to methods annotated with {@code @Audited}. */
@Aspect
public class AuditAspect {

  private static final int DEFAULT_FAILURE_STATUS = 500;

  private final AuditPublisher publisher;

  /**
   * Creates the aspect with the given publisher.
   *
   * @param publisher the audit publisher
   */
  public AuditAspect(AuditPublisher publisher) {
    this.publisher = publisher;
  }

  /**
   * Audits calls to methods annotated with {@link Audited}.
   *
   * @param joinPoint the intercepted invocation
   * @param audited the annotation on the intercepted method
   * @return the result of the intercepted invocation
   * @throws Throwable any exception thrown by the intercepted invocation
   */
  @Around("@annotation(audited)")
  public Object auditEndpoint(ProceedingJoinPoint joinPoint, Audited audited) throws Throwable {
    long start = System.currentTimeMillis();
    ServletRequestAttributes attrs =
        (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
    if (attrs == null) {
      // Non-web context; just proceed without auditing.
      return joinPoint.proceed();
    }
    HttpServletRequest request = attrs.getRequest();
    HttpServletResponse response = attrs.getResponse();
    String action = audited.value();
    String httpMethod = request.getMethod();
    String pathTemplate =
        (String) request.getAttribute(HandlerMapping.BEST_MATCHING_PATTERN_ATTRIBUTE);
    if (pathTemplate == null) {
      pathTemplate = request.getRequestURI();
    }
    Object result;
    try {
      result = joinPoint.proceed();
    } catch (Throwable t) {
      long duration = System.currentTimeMillis() - start;
      int status = resolvedFailureStatus(response);
      emitEvent(
          action,
          httpMethod,
          pathTemplate,
          status,
          duration,
          EndpointCalled.Outcome.FAILURE,
          t.getClass().getName());
      throw t;
    }
    long duration = System.currentTimeMillis() - start;
    int status = response == null ? 200 : response.getStatus();
    emitEvent(
        action, httpMethod, pathTemplate, status, duration, EndpointCalled.Outcome.SUCCESS, null);
    return result;
  }

  private static int resolvedFailureStatus(HttpServletResponse response) {
    if (response != null && response.isCommitted()) {
      return response.getStatus();
    }
    return DEFAULT_FAILURE_STATUS;
  }

  private void emitEvent(
      String action,
      String httpMethod,
      String pathTemplate,
      int status,
      long duration,
      EndpointCalled.Outcome outcome,
      String exceptionClass) {
    try {
      String actor = publisher.getActor();
      if (actor == null) {
        actor = "anonymous";
      }
      publisher.publish(
          new EndpointCalled(
              action, httpMethod, pathTemplate, status, duration, outcome, exceptionClass, actor));
    } catch (Throwable t) {
      publisher.recordFailure(t);
    }
  }
}
