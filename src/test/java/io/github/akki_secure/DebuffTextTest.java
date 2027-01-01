package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import org.bukkit.ChatColor;
import org.junit.jupiter.api.Test;

class DebuffTextTest {

  @Test
  void デバフがなければ何も出さない() {
    assertEquals("", DebuffText.render(List.of()));
  }

  @Test
  void 移動低下は青で名前が出る() {
    assertEquals(ChatColor.BLUE + "移動低下", DebuffText.render(List.of(Debuff.SLOWNESS)));
  }

  @Test
  void 複数のデバフはそれぞれの色で並ぶ() {
    assertEquals(
        ChatColor.BLUE + "移動低下 " + ChatColor.GRAY + "弱体化",
        DebuffText.render(List.of(Debuff.SLOWNESS, Debuff.WEAKNESS)));
  }
}
