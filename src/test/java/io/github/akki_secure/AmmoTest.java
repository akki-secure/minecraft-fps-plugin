package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class AmmoTest {

  @Test
  void 撃つと1発減る() {
    assertEquals("29 / 30", Ammo.full().consume().display());
  }

  @Test
  void 三十発撃つと空になり0より減らない() {
    Ammo ammo = Ammo.full();
    for (int i = 0; i < 31; i++) {
      ammo = ammo.consume();
    }
    assertTrue(ammo.isEmpty());
    assertEquals(0, ammo.rounds());
  }
}
