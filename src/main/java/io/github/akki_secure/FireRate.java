package io.github.akki_secure;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public final class FireRate {

  private static final long INTERVAL_MILLIS = 200;
  private static final long TOLERANCE_MILLIS = 50;

  private final Map<UUID, Long> nextShot = new HashMap<>();

  public boolean tryFire(UUID shooter, long nowMillis) {
    long next = nextShot.getOrDefault(shooter, nowMillis);
    if (nowMillis < next - TOLERANCE_MILLIS) {
      return false;
    }
    nextShot.put(shooter, Math.max(next, nowMillis) + INTERVAL_MILLIS);
    return true;
  }
}
