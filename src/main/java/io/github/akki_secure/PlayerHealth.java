package io.github.akki_secure;

import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;

public final class PlayerHealth implements Listener {

  private static final double MAX_HEALTH = 300;
  private static final double BAR_SCALE = 20;

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    apply(event.getPlayer());
  }

  public void apply(Player player) {
    AttributeInstance max = player.getAttribute(Attribute.MAX_HEALTH);
    if (max.getBaseValue() != MAX_HEALTH) {
      max.setBaseValue(MAX_HEALTH);
      player.setHealth(max.getValue());
    }
    player.setHealthScale(BAR_SCALE);
  }
}
