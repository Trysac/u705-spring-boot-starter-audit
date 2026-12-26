package io.github.trysac.spring_boot_starter_audit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import java.lang.reflect.Constructor;
import org.junit.jupiter.api.Test;

class TextTest {

  @Test
  void placeholdersBehave() throws Exception {
    BlankInputException exception = new BlankInputException();
    assertEquals("input is blank", exception.getMessage());
    Constructor<Text> constructor = Text.class.getDeclaredConstructor();
    constructor.setAccessible(true);
    assertNotNull(constructor.newInstance());
  }
}
