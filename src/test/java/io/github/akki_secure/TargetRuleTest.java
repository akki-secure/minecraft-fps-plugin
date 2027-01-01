package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.bukkit.GameMode;
import org.junit.jupiter.api.Test;

class TargetRuleTest {

  @Test
  void 他のサバイバルとアドベンチャーのプレイヤーには当たる() {
    assertTrue(TargetRule.canHitPlayer(false, GameMode.SURVIVAL));
    assertTrue(TargetRule.canHitPlayer(false, GameMode.ADVENTURE));
  }

  @Test
  void 撃った本人には当たらない() {
    assertFalse(TargetRule.canHitPlayer(true, GameMode.SURVIVAL));
  }

  @Test
  void クリエイティブと観戦中には当たらない() {
    assertFalse(TargetRule.canHitPlayer(false, GameMode.CREATIVE));
    assertFalse(TargetRule.canHitPlayer(false, GameMode.SPECTATOR));
  }
}
