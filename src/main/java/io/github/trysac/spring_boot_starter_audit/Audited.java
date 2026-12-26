package io.github.trysac.spring_boot_starter_audit;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Marks a method (typically a controller endpoint) for audit logging. */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface Audited {

  /**
   * Action name, e.g. {@code order.create}.
   *
   * @return the action name
   */
  String value();
}
