package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class TextPropertiesTest {

  @Test
  void auditPropertiesExposeDefaultsAndSetters() {
    AuditProperties properties = new AuditProperties();
    assertTrue(properties.isEnabled());
    assertEquals(List.of(), properties.getMask());

    properties.setEnabled(false);
    assertFalse(properties.isEnabled());
    properties.setMask(List.of("password", "card"));
    assertEquals(List.of("password", "card"), properties.getMask());
  }
}
