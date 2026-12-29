package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ItemKindTest {

  @Test
  void ヴォルトは1丁渡す() {
    assertEquals("ヴォルト", ItemKind.VOLT.displayName());
    assertEquals(1, ItemKind.VOLT.giveAmount());
  }

  @Test
  void 弾倉は3個渡す() {
    assertEquals("ヴォルトの弾倉", ItemKind.MAGAZINE.displayName());
    assertEquals(3, ItemKind.MAGAZINE.giveAmount());
  }
}
