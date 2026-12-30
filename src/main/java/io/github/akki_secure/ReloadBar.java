package io.github.akki_secure;

import org.bukkit.ChatColor;

public final class ReloadBar {

  private static final int LENGTH = 10;

  private ReloadBar() {}

  public static String render(int elapsed, int total) {
    int filled = elapsed * LENGTH / total;
    return "リロード中 "
        + ChatColor.BLUE
        + "■".repeat(filled)
        + ChatColor.GRAY
        + "■".repeat(LENGTH - filled);
  }
}
