package io.github.akki_secure;

import java.time.Instant;
import java.util.logging.Logger;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class VoltCommand {

  private final WeaponItems items;
  private final Logger logger;

  public VoltCommand(WeaponItems items, Logger logger) {
    this.items = items;
    this.logger = logger;
  }

  public boolean run(CommandSender sender) {
    if (!(sender instanceof Player player)) {
      sender.sendMessage("このコマンドはゲーム内で使ってください。");
      return true;
    }
    boolean full = false;
    for (ItemKind kind : ItemKind.values()) {
      ItemStack item = items.create(kind);
      full |= !player.getInventory().addItem(item).isEmpty();
    }
    if (full) {
      player.sendMessage("持ち物がいっぱいのため、一部を受け取れませんでした。");
    }
    logger.info(EventLog.toJson(Instant.now(), "volt_given", player.getName()));
    return true;
  }
}
