package io.github.akki_secure;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class AmmoDisplay {

  private static final long NOTICE_MILLIS = 2000;

  private final WeaponItems items;
  private final Map<UUID, Message> messages = new HashMap<>();

  public AmmoDisplay(WeaponItems items) {
    this.items = items;
  }

  public void show(Player player) {
    ItemStack held = player.getInventory().getItemInMainHand();
    if (!items.isVolt(held)) {
      return;
    }
    Message message = messages.get(player.getUniqueId());
    boolean active = message != null && System.nanoTime() < message.until();
    send(player, active ? message.text() : items.readAmmo(held).display());
  }

  public void notice(Player player, String text) {
    put(player, text, System.nanoTime() + NOTICE_MILLIS * 1_000_000);
  }

  public void progress(Player player, String text) {
    put(player, text, Long.MAX_VALUE);
  }

  public void clear(Player player) {
    messages.remove(player.getUniqueId());
    send(player, "");
  }

  private void put(Player player, String text, long until) {
    messages.put(player.getUniqueId(), new Message(text, until));
    send(player, text);
  }

  private void send(Player player, String text) {
    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, TextComponent.fromLegacy(text));
  }

  private record Message(String text, long until) {}
}
