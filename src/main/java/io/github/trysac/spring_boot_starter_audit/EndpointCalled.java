package io.github.trysac.spring_boot_starter_audit;

import java.util.Objects;

/** Event published when an endpoint annotated with {@code @Audited} is called. */
public final class EndpointCalled extends AuditEvent {

  /** Outcome of the endpoint call. */
  public enum Outcome {
    /** The endpoint returned normally. */
    SUCCESS,
    /** The endpoint threw an exception. */
    FAILURE
  }

  private final String action;
  private final String httpMethod;
  private final String path;
  private final int status;
  private final long durationMs;
  private final Outcome outcome;
  private final String exceptionClass;

  /**
   * Creates an endpoint call event.
   *
   * @param action the configured action name
   * @param httpMethod the HTTP method
   * @param path the matched path template
   * @param status the HTTP status
   * @param durationMs the call duration in milliseconds
   * @param outcome the call outcome
   * @param exceptionClass the exception class name when the call failed
   * @param actor the actor associated with the call
   */
  public EndpointCalled(
      String action,
      String httpMethod,
      String path,
      int status,
      long durationMs,
      Outcome outcome,
      String exceptionClass,
      String actor) {
    super(Type.ENDPOINT_CALLED, actor);
    this.action = Objects.requireNonNull(action, "action");
    this.httpMethod = Objects.requireNonNull(httpMethod, "httpMethod");
    this.path = Objects.requireNonNull(path, "path");
    this.status = status;
    this.durationMs = durationMs;
    this.outcome = Objects.requireNonNull(outcome, "outcome");
    this.exceptionClass = exceptionClass;
  }

  /**
   * Returns the configured action name.
   *
   * @return the action name
   */
  public String getAction() {
    return action;
  }

  /**
   * Returns the HTTP method of the call.
   *
   * @return the HTTP method
   */
  public String getHttpMethod() {
    return httpMethod;
  }

  /**
   * Returns the matched path template.
   *
   * @return the path template
   */
  public String getPath() {
    return path;
  }

  /**
   * Returns the HTTP status.
   *
   * @return the HTTP status
   */
  public int getStatus() {
    return status;
  }

  /**
   * Returns the call duration in milliseconds.
   *
   * @return the duration in milliseconds
   */
  public long getDurationMs() {
    return durationMs;
  }

  /**
   * Returns the outcome of the call.
   *
   * @return the outcome
   */
  public Outcome getOutcome() {
    return outcome;
  }

  /**
   * Returns the exception class name when the call failed.
   *
   * @return the exception class name, or {@code null} on success
   */
  public String getExceptionClass() {
    return exceptionClass;
  }
}
