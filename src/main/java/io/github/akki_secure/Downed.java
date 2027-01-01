package io.github.akki_secure;

import java.time.Instant;
import java.util.logging.Logger;
import org.bukkit.GameRule;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.event.world.WorldLoadEvent;
import org.bukkit.plugin.Plugin;

public final class Downed implements Listener {

  private final Plugin plugin;
  private final Logger logger;

  public Downed(Plugin plugin, Logger logger) {
    this.plugin = plugin;
    this.logger = logger;
  }

  public void apply(World world) {
    world.setGameRule(GameRule.IMMEDIATE_RESPAWN, true);
  }

  @EventHandler
  public void onWorldLoad(WorldLoadEvent event) {
    apply(event.getWorld());
  }

  @EventHandler
  public void onDeath(PlayerDeathEvent event) {
    Player player = event.getEntity();
    event.setKeepInventory(true);
    event.getDrops().clear();
    event.setKeepLevel(true);
    event.setDroppedExp(0);
    event.setDeathMessage(player.getName() + " は やられた!");
    logger.info(EventLog.toJson(Instant.now(), "player_downed", player.getName()));
  }

  @EventHandler
  public void onRespawn(PlayerRespawnEvent event) {
    Player player = event.getPlayer();
    if (event.getRespawnReason() != PlayerRespawnEvent.RespawnReason.DEATH) {
      return;
    }
    plugin
        .getServer()
        .getScheduler()
        .runTask(
            plugin, () -> player.sendTitle("やられた!", "もういちど チャレンジ!", 10, 40, 10));
  }
}
