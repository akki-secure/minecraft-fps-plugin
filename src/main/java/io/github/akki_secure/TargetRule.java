package io.github.akki_secure;

import org.bukkit.GameMode;

public final class TargetRule {

  private TargetRule() {}

  public static boolean canHitPlayer(boolean shooter, GameMode mode) {
    return !shooter && (mode == GameMode.SURVIVAL || mode == GameMode.ADVENTURE);
  }
}
