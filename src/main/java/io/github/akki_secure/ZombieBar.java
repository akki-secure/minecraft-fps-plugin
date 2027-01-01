package io.github.akki_secure;

import org.bukkit.attribute.Attribute;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Zombie;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.CreatureSpawnEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityRegainHealthEvent;
import org.bukkit.plugin.Plugin;

public final class ZombieBar implements Listener {

  private final Plugin plugin;

  public ZombieBar(Plugin plugin) {
    this.plugin = plugin;
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onSpawn(CreatureSpawnEvent event) {
    updateLater(event.getEntity());
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onDamage(EntityDamageEvent event) {
    updateLater(event.getEntity());
  }

  @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
  public void onRegain(EntityRegainHealthEvent event) {
    updateLater(event.getEntity());
  }

  private void updateLater(Entity entity) {
    if (entity instanceof Zombie zombie) {
      plugin.getServer().getScheduler().runTask(plugin, () -> update(zombie));
    }
  }

  private void update(Zombie zombie) {
    if (!zombie.isValid()) {
      return;
    }
    double max = zombie.getAttribute(Attribute.MAX_HEALTH).getValue();
    zombie.setCustomName(HpBar.render(zombie.getHealth(), max));
    zombie.setCustomNameVisible(true);
  }
}
