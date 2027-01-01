package io.github.akki_secure;

import org.bukkit.ChatColor;

public final class HpBar {

  private static final int LENGTH = 10;

  private HpBar() {}

  public static String render(double health, double max) {
    int filled = Math.clamp((int) Math.ceil(health * LENGTH / max), 0, LENGTH);
    return ChatColor.RED
        + "■".repeat(filled)
        + ChatColor.DARK_GRAY
        + "■".repeat(LENGTH - filled);
  }
}
