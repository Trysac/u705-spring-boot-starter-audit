package io.github.trysac.spring_boot_starter_audit;

/** Provides the actor (user) associated with audit events. */
public interface ActorProvider {

  /**
   * Returns the actor for the current request or operation.
   *
   * @return the actor name
   */
  String getActor();
}
