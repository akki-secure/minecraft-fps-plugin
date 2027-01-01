package io.github.akki_secure;

import org.bukkit.ChatColor;

public enum Debuff {
  SLOWNESS("移動低下", ChatColor.BLUE),
  WEAKNESS("弱体化", ChatColor.GRAY),
  HUNGER("空腹", ChatColor.GOLD),
  DARKNESS("暗闇", ChatColor.DARK_GRAY),
  MINING_FATIGUE("採掘低下", ChatColor.DARK_AQUA),
  NAUSEA("めまい", ChatColor.DARK_GREEN);

  private final String label;
  private final ChatColor color;

  Debuff(String label, ChatColor color) {
    this.label = label;
    this.color = color;
  }

  public String label() {
    return label;
  }

  public ChatColor color() {
    return color;
  }
}
