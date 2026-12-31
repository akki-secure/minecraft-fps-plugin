package io.github.akki_secure;

import java.time.Instant;
import java.util.List;
import java.util.logging.Logger;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.Vector;

public final class VoltCommand {

  private static final double TARGET_HEALTH = 100;
  private static final double TARGET_DISTANCE = 5;

  private final WeaponItems items;
  private final Logger logger;

  public VoltCommand(WeaponItems items, Logger logger) {
    this.items = items;
    this.logger = logger;
  }

  public boolean run(CommandSender sender, String[] args) {
    if (!(sender instanceof Player player)) {
      sender.sendMessage("このコマンドはゲーム内で使ってください。");
      return true;
    }
    if (args.length == 0) {
      give(player);
      return true;
    }
    if (args.length == 1 && args[0].equals("target")) {
      spawnTarget(player);
      return true;
    }
    if (args.length == 1 && args[0].equals("scope")) {
      givePart(player, ItemKind.SCOPE, "scope_given");
      return true;
    }
    if (args.length == 1 && args[0].equals("light")) {
      givePart(player, ItemKind.LIGHT, "light_given");
      return true;
    }
    return false;
  }

  private void give(Player player) {
    boolean full = false;
    for (ItemKind kind : List.of(ItemKind.VOLT, ItemKind.MAGAZINE)) {
      full |= !add(player, kind);
    }
    if (full) {
      player.sendMessage("持ち物がいっぱいのため、一部を受け取れませんでした。");
    }
    logger.info(EventLog.toJson(Instant.now(), "volt_given", player.getName()));
  }

  private void givePart(Player player, ItemKind part, String event) {
    if (!add(player, part)) {
      player.sendMessage("持ち物がいっぱいのため、受け取れませんでした。");
      return;
    }
    logger.info(EventLog.toJson(Instant.now(), event, player.getName()));
  }

  private boolean add(Player player, ItemKind kind) {
    return player.getInventory().addItem(items.create(kind)).isEmpty();
  }

  private void spawnTarget(Player player) {
    Location location = player.getLocation();
    Vector forward = location.getDirection().setY(0).normalize().multiply(TARGET_DISTANCE);
    location.add(forward);
    player
        .getWorld()
        .spawn(
            location,
            Zombie.class,
            zombie -> {
              zombie.setAdult();
              zombie.setAI(false);
              zombie.getAttribute(Attribute.MAX_HEALTH).setBaseValue(TARGET_HEALTH);
              zombie.setHealth(TARGET_HEALTH);
              zombie.getEquipment().setHelmet(new ItemStack(Material.IRON_HELMET));
            });
    logger.info(EventLog.toJson(Instant.now(), "target_spawned", player.getName()));
  }
}
