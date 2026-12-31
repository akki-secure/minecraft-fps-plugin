package io.github.akki_secure;

import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryPickupItemEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.util.Vector;

public final class Casings implements Listener {

  private static final long LIFETIME_TICKS = 40;
  private static final int NEVER_PICK_UP = 32767;

  private final Plugin plugin;
  private final WeaponItems items;

  public Casings(Plugin plugin, WeaponItems items) {
    this.plugin = plugin;
    this.items = items;
  }

  public static Vector right(float yaw) {
    double radians = Math.toRadians(yaw);
    return new Vector(-Math.cos(radians), 0, -Math.sin(radians));
  }

  public void eject(Player player) {
    Location eye = player.getEyeLocation();
    Vector side = right(eye.getYaw());
    Location port =
        eye.clone()
            .add(eye.getDirection().multiply(0.6))
            .add(side.clone().multiply(0.3))
            .subtract(0, 0.25, 0);
    Item casing =
        player
            .getWorld()
            .dropItem(
                port,
                items.create(ItemKind.CASING),
                item -> {
                  item.setPickupDelay(NEVER_PICK_UP);
                  item.setPersistent(false);
                  item.setVelocity(side.clone().multiply(0.15).setY(0.15));
                });
    plugin.getServer().getScheduler().runTaskLater(plugin, casing::remove, LIFETIME_TICKS);
  }

  @EventHandler
  public void onHopperPickup(InventoryPickupItemEvent event) {
    if (items.isCasing(event.getItem().getItemStack())) {
      event.setCancelled(true);
    }
  }
}
