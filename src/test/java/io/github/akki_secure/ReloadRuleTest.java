package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ReloadRuleTest {

  @Test
  void 弾が減っていて弾倉があれば開始する() {
    assertEquals(ReloadRule.START, ReloadRule.decide(new Ammo(12), true));
  }

  @Test
  void 満タンなら何もしない() {
    assertEquals(ReloadRule.FULL, ReloadRule.decide(Ammo.full(), true));
    assertEquals(ReloadRule.FULL, ReloadRule.decide(Ammo.full(), false));
  }

  @Test
  void 弾倉がなければ開始しない() {
    assertEquals(ReloadRule.NO_MAGAZINE, ReloadRule.decide(new Ammo(0), false));
  }
}
