package io.github.akki_secure;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public final class ReloadListener implements Listener {

  private static final int RELOAD_TICKS = 40;

  private final Plugin plugin;
  private final WeaponItems items;
  private final Hud display;
  private final Logger logger;
  private final Map<UUID, BukkitTask> reloads = new HashMap<>();

  public ReloadListener(Plugin plugin, WeaponItems items, Hud display, Logger logger) {
    this.plugin = plugin;
    this.items = items;
    this.display = display;
    this.logger = logger;
  }

  public boolean isReloading(Player player) {
    return reloads.containsKey(player.getUniqueId());
  }

  @EventHandler
  public void onSwapHand(PlayerSwapHandItemsEvent event) {
    Player player = event.getPlayer();
    ItemStack held = player.getInventory().getItemInMainHand();
    if (!items.isVolt(held)) {
      return;
    }
    event.setCancelled(true);
    if (isReloading(player)) {
      return;
    }
    boolean hasMagazine = findMagazine(player.getInventory()) >= 0;
    switch (ReloadRule.decide(items.readAmmo(held), hasMagazine)) {
      case START -> start(player, held.clone());
      case NO_MAGAZINE -> display.notice(player, "弾倉がありません");
      case FULL -> {}
    }
  }

  @EventHandler
  public void onItemHeld(PlayerItemHeldEvent event) {
    if (isReloading(event.getPlayer())) {
      cancel(event.getPlayer());
    }
  }

  @EventHandler
  public void onDeath(PlayerDeathEvent event) {
    if (isReloading(event.getEntity())) {
      cancel(event.getEntity());
    }
  }

  private void start(Player player, ItemStack volt) {
    AtomicInteger elapsed = new AtomicInteger();
    BukkitTask task =
        plugin
            .getServer()
            .getScheduler()
            .runTaskTimer(plugin, () -> tick(player, volt, elapsed.incrementAndGet()), 1, 1);
    reloads.put(player.getUniqueId(), task);
    playSound(player, Sound.BLOCK_IRON_TRAPDOOR_OPEN);
    display.progress(player, ReloadBar.render(0, RELOAD_TICKS));
  }

  private void tick(Player player, ItemStack volt, int elapsed) {
    if (!player.isOnline()
        || player.isDead()
        || !volt.equals(player.getInventory().getItemInMainHand())) {
      cancel(player);
      return;
    }
    if (elapsed < RELOAD_TICKS) {
      display.progress(player, ReloadBar.render(elapsed, RELOAD_TICKS));
      return;
    }
    finish(player);
  }

  private void finish(Player player) {
    PlayerInventory inventory = player.getInventory();
    int slot = findMagazine(inventory);
    if (slot < 0) {
      cancel(player);
      return;
    }
    ItemStack magazine = inventory.getItem(slot);
    magazine.setAmount(magazine.getAmount() - 1);
    inventory.setItem(slot, magazine);
    ItemStack volt = inventory.getItemInMainHand();
    items.writeAmmo(volt, Ammo.full());
    inventory.setItemInMainHand(volt);
    stop(player);
    playSound(player, Sound.BLOCK_IRON_TRAPDOOR_CLOSE);
    display.show(player);
    logger.info(EventLog.toJson(Instant.now(), "volt_reloaded", player.getName()));
  }

  private void cancel(Player player) {
    stop(player);
    logger.info(EventLog.toJson(Instant.now(), "volt_reload_cancelled", player.getName()));
  }

  private void stop(Player player) {
    reloads.remove(player.getUniqueId()).cancel();
    display.clear(player);
  }

  private int findMagazine(PlayerInventory inventory) {
    for (int slot = 0; slot < inventory.getSize(); slot++) {
      if (items.isMagazine(inventory.getItem(slot))) {
        return slot;
      }
    }
    return -1;
  }

  private void playSound(Player player, Sound sound) {
    player.getWorld().playSound(player.getEyeLocation(), sound, 1.0f, 1.5f);
  }
}
