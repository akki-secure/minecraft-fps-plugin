package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class AimRuleTest {

  @Test
  void しゃがんでヴォルトを持つと少し遅くなる() {
    assertEquals(new AimRule(-0.3, 0), AimRule.of(true, true, false));
  }

  @Test
  void スコープ付きは大きく遅くしてしゃがみ速度を補う() {
    assertEquals(new AimRule(-0.9, 0.7), AimRule.of(true, true, true));
  }

  @Test
  void しゃがんでいなければ変えない() {
    assertEquals(new AimRule(0, 0), AimRule.of(false, true, true));
  }

  @Test
  void 別のアイテムを持っていれば変えない() {
    assertEquals(new AimRule(0, 0), AimRule.of(true, false, false));
  }
}
