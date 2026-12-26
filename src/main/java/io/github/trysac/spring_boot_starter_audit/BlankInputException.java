package io.github.trysac.spring_boot_starter_audit;

/** Placeholder for template compatibility (not used). */
public class BlankInputException extends RuntimeException {

  private static final long serialVersionUID = 1L;

  /** Creates an exception reporting blank input. */
  public BlankInputException() {
    super("input is blank");
  }
}
