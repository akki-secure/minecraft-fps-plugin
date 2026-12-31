package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class CasingsTest {

  @Test
  void 南を向くと右は西() {
    assertEquals(-1, Casings.right(0).getX(), 1e-9);
    assertEquals(0, Casings.right(0).getZ(), 1e-9);
  }

  @Test
  void 西を向くと右は北() {
    assertEquals(0, Casings.right(90).getX(), 1e-9);
    assertEquals(-1, Casings.right(90).getZ(), 1e-9);
  }
}
