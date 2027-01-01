package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

class HpBarTest {

  @Test
  void 満タンはすべて赤() {
    assertEquals(bar(10), HpBar.render(100, 100));
  }

  @Test
  void 一発当たると赤が8個になる() {
    assertEquals(bar(8), HpBar.render(80, 100));
  }

  @Test
  void 少しでも体力があれば赤が1個残る() {
    assertEquals(bar(1), HpBar.render(0.5, 100));
  }

  @Test
  void 体力がなければすべて灰色() {
    assertEquals(bar(0), HpBar.render(0, 100));
  }

  private String bar(int filled) {
    return ChatColor.RED + "■".repeat(filled) + ChatColor.DARK_GRAY + "■".repeat(10 - filled);
  }
}
