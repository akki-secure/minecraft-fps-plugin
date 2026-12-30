package io.github.akki_secure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;
import org.junit.jupiter.api.Test;

class FireRateTest {

  private final FireRate fireRate = new FireRate();
  private final UUID shooter = UUID.randomUUID();

  @Test
  void 間隔が短すぎると撃てない() {
    assertTrue(fireRate.tryFire(shooter, 1000));
    assertFalse(fireRate.tryFire(shooter, 1100));
  }

  @Test
  void 通信の揺れで少し早く届いても撃てる() {
    assertTrue(fireRate.tryFire(shooter, 1000));
    assertTrue(fireRate.tryFire(shooter, 1150));
  }

  @Test
  void 連打しても平均で毎秒5発を超えない() {
    int shots = 0;
    for (long now = 0; now < 10_000; now += 10) {
      if (fireRate.tryFire(shooter, now)) {
        shots++;
      }
    }
    assertEquals(51, shots);
  }

  @Test
  void 人ごとに別々に数える() {
    assertTrue(fireRate.tryFire(shooter, 1000));
    assertTrue(fireRate.tryFire(UUID.randomUUID(), 1000));
  }
}
