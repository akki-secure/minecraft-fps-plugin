package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.bukkit.event.inventory.ClickType;
import org.junit.jupiter.api.Test;

class AttachRuleTest {

  @Test
  void 部品を持ってヴォルトを左クリックすると付く() {
    assertEquals(
        AttachRule.ATTACH, AttachRule.decide(ClickType.LEFT, false, true, true, false, false));
  }

  @Test
  void 別の部品が付いていても付けられる() {
    assertEquals(
        AttachRule.ATTACH, AttachRule.decide(ClickType.LEFT, false, true, true, false, true));
  }

  @Test
  void 何も持たずに部品付きを右クリックすると外れる() {
    assertEquals(
        AttachRule.DETACH, AttachRule.decide(ClickType.RIGHT, true, false, true, false, true));
  }

  @Test
  void 同じ部品を重ねても何も起きない() {
    assertEquals(
        AttachRule.IGNORE, AttachRule.decide(ClickType.LEFT, false, true, true, true, true));
    assertEquals(
        AttachRule.IGNORE, AttachRule.decide(ClickType.RIGHT, false, true, true, true, true));
  }

  @Test
  void 部品がないヴォルトの右クリックは通常どおり() {
    assertEquals(
        AttachRule.PASS, AttachRule.decide(ClickType.RIGHT, true, false, true, false, false));
  }

  @Test
  void ヴォルト以外のクリックは通常どおり() {
    assertEquals(
        AttachRule.PASS, AttachRule.decide(ClickType.LEFT, false, true, false, false, false));
  }

  @Test
  void シフトクリックは通常どおり() {
    assertEquals(
        AttachRule.PASS,
        AttachRule.decide(ClickType.SHIFT_RIGHT, true, false, true, false, true));
  }
}
