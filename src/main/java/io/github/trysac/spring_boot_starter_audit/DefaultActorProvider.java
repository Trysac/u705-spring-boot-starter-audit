package io.github.trysac.spring_boot_starter_audit;

/** Default actor provider returning {@code anonymous}. */
public class DefaultActorProvider implements ActorProvider {

  /** Creates the default actor provider. */
  public DefaultActorProvider() {}

  @Override
  public String getActor() {
    return "anonymous";
  }
}
