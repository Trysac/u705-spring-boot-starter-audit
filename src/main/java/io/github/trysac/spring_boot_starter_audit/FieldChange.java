package io.github.trysac.spring_boot_starter_audit;

import java.util.Objects;

/** Represents a single field change in an {@link EntityChanged} event. */
public final class FieldChange {

  private final String field;
  private final Object oldValue;
  private final Object newValue;

  /**
   * Creates a field change.
   *
   * @param field the field name
   * @param oldValue the old value
   * @param newValue the new value
   */
  public FieldChange(String field, Object oldValue, Object newValue) {
    this.field = Objects.requireNonNull(field, "field");
    this.oldValue = oldValue;
    this.newValue = newValue;
  }

  /**
   * Returns the field name.
   *
   * @return the field name
   */
  public String getField() {
    return field;
  }

  /**
   * Returns the old value.
   *
   * @return the old value
   */
  public Object getOldValue() {
    return oldValue;
  }

  /**
   * Returns the new value.
   *
   * @return the new value
   */
  public Object getNewValue() {
    return newValue;
  }
}
