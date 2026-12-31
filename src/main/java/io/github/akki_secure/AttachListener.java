package io.github.akki_secure;

import java.time.Instant;
import java.util.logging.Logger;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemStack;

public final class AttachListener implements Listener {

  private final WeaponItems items;
  private final Logger logger;

  public AttachListener(WeaponItems items, Logger logger) {
    this.items = items;
    this.logger = logger;
  }

  @EventHandler(ignoreCancelled = true)
  public void onClick(InventoryClickEvent event) {
    if (event.getWhoClicked().getGameMode() == GameMode.CREATIVE) {
      return;
    }
    ItemStack cursor = event.getCursor();
    ItemStack target = event.getCurrentItem();
    ItemKind part = items.partOf(cursor);
    AttachRule rule =
        AttachRule.decide(
            event.getClick(),
            cursor == null || cursor.getType() == Material.AIR,
            part != null,
            items.isVolt(target),
            part != null && items.has(target, part),
            items.hasScope(target) || items.hasLight(target));
    if (rule == AttachRule.PASS) {
      return;
    }
    event.setCancelled(true);
    if (rule == AttachRule.ATTACH) {
      items.setPart(target, part, true);
      event.setCurrentItem(target);
      cursor.setAmount(cursor.getAmount() - 1);
      event.getView().setCursor(cursor);
      log(part.id() + "_attached", event.getWhoClicked().getName());
    }
    if (rule == AttachRule.DETACH) {
      ItemKind removed = items.hasLight(target) ? ItemKind.LIGHT : ItemKind.SCOPE;
      items.setPart(target, removed, false);
      event.setCurrentItem(target);
      event.getView().setCursor(items.create(removed));
      log(removed.id() + "_detached", event.getWhoClicked().getName());
    }
  }

  private void log(String name, String actor) {
    logger.info(EventLog.toJson(Instant.now(), name, actor));
  }
}
