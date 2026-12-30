package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

class ReloadBarTest {

  @Test
  void 開始時はすべて灰色() {
    assertEquals(bar(0), ReloadBar.render(0, 40));
  }

  @Test
  void 半分で青が5個になる() {
    assertEquals(bar(5), ReloadBar.render(20, 40));
  }

  @Test
  void 終了時はすべて青() {
    assertEquals(bar(10), ReloadBar.render(40, 40));
  }

  private String bar(int filled) {
    return "リロード中 "
        + ChatColor.BLUE
        + "■".repeat(filled)
        + ChatColor.GRAY
        + "■".repeat(10 - filled);
  }
}
