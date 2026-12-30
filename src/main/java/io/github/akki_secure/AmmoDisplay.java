package io.github.akki_secure;

import net.md_5.bungee.api.ChatMessageType;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public final class AmmoDisplay {

  private final WeaponItems items;

  public AmmoDisplay(WeaponItems items) {
    this.items = items;
  }

  public void show(Player player) {
    ItemStack held = player.getInventory().getItemInMainHand();
    if (!items.isVolt(held)) {
      return;
    }
    String text = items.readAmmo(held).display();
    player.spigot().sendMessage(ChatMessageType.ACTION_BAR, new TextComponent(text));
  }
}
