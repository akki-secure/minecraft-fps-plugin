package io.github.akki_secure;

import java.time.Instant;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.logging.Logger;
import org.bukkit.FluidCollisionMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.RayTraceResult;
import org.bukkit.util.Vector;

public final class Flashlight implements Listener {

  private static final double RANGE = 24;
  private static final long TOGGLE_INTERVAL_MILLIS = 300;

  private final WeaponItems items;
  private final Logger logger;
  private final Set<UUID> lit = new HashSet<>();
  private final Map<UUID, Set<Location>> shown = new HashMap<>();
  private final Map<UUID, Long> toggled = new HashMap<>();

  public Flashlight(WeaponItems items, Logger logger) {
    this.items = items;
    this.logger = logger;
  }

  @EventHandler
  public void onLeftClick(PlayerInteractEvent event) {
    Action action = event.getAction();
    if (event.getHand() != EquipmentSlot.HAND
        || (action != Action.LEFT_CLICK_AIR && action != Action.LEFT_CLICK_BLOCK)) {
      return;
    }
    Player player = event.getPlayer();
    if (!items.hasLight(player.getInventory().getItemInMainHand())) {
      return;
    }
    long now = System.nanoTime() / 1_000_000;
    Long last = toggled.put(player.getUniqueId(), now);
    if (last != null && now - last < TOGGLE_INTERVAL_MILLIS) {
      return;
    }
    boolean on = lit.add(player.getUniqueId());
    if (!on) {
      lit.remove(player.getUniqueId());
    }
    player.playSound(player.getLocation(), Sound.BLOCK_LEVER_CLICK, 0.6f, on ? 1.6f : 1.2f);
    logger.info(
        EventLog.toJson(Instant.now(), on ? "volt_light_on" : "volt_light_off", player.getName()));
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    UUID id = event.getPlayer().getUniqueId();
    lit.remove(id);
    shown.remove(id);
    toggled.remove(id);
  }

  public void update(Player player) {
    ItemStack held = player.getInventory().getItemInMainHand();
    boolean shine =
        lit.contains(player.getUniqueId()) && !player.isDead() && items.hasLight(held);
    show(player, shine ? spots(player) : Set.of());
  }

  public void clear(Player player) {
    show(player, Set.of());
  }

  private Set<Location> spots(Player player) {
    Location eye = player.getEyeLocation();
    Vector direction = eye.getDirection();
    RayTraceResult result =
        player.getWorld().rayTraceBlocks(eye, direction, RANGE, FluidCollisionMode.NEVER, true);
    double distance =
        result == null ? RANGE : result.getHitPosition().distance(eye.toVector()) - 0.5;
    Location far = eye.clone().add(direction.clone().multiply(Math.max(distance, 0)));
    Set<Location> spots = new HashSet<>();
    for (Location location : new Location[] {eye, far}) {
      if (location.getBlock().getType().isAir()) {
        spots.add(location.getBlock().getLocation());
      }
    }
    return spots;
  }

  private void show(Player player, Set<Location> next) {
    Set<Location> previous = shown.getOrDefault(player.getUniqueId(), Set.of());
    if (previous.equals(next)) {
      return;
    }
    for (Location location : previous) {
      if (!next.contains(location) && location.getWorld().equals(player.getWorld())) {
        player.sendBlockChange(location, location.getBlock().getBlockData());
      }
    }
    for (Location location : next) {
      if (!previous.contains(location)) {
        player.sendBlockChange(location, Material.LIGHT.createBlockData());
      }
    }
    shown.put(player.getUniqueId(), next);
  }
}
