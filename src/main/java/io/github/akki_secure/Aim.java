package io.github.akki_secure;

import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public final class Aim implements Listener {

  private final WeaponItems items;
  private final NamespacedKey key;

  public Aim(Plugin plugin, WeaponItems items) {
    this.items = items;
    this.key = new NamespacedKey(plugin, "aim");
  }

  public void update(Player player) {
    ItemStack held = player.getInventory().getItemInMainHand();
    apply(
        player,
        AimRule.of(
            player.isSneaking() && !player.isDead(), items.isVolt(held), items.hasScope(held)));
  }

  public void clear(Player player) {
    apply(player, AimRule.of(false, false, false));
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    clear(event.getPlayer());
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    clear(event.getPlayer());
  }

  private void apply(Player player, AimRule rule) {
    set(
        player.getAttribute(Attribute.MOVEMENT_SPEED),
        rule.movement(),
        AttributeModifier.Operation.MULTIPLY_SCALAR_1);
    set(
        player.getAttribute(Attribute.SNEAKING_SPEED),
        rule.sneaking(),
        AttributeModifier.Operation.ADD_NUMBER);
  }

  private void set(AttributeInstance attribute, double amount, AttributeModifier.Operation how) {
    AttributeModifier current =
        attribute.getModifiers().stream()
            .filter(modifier -> modifier.getKey().equals(key))
            .findFirst()
            .orElse(null);
    if (current != null && current.getAmount() == amount) {
      return;
    }
    if (current != null) {
      attribute.removeModifier(current);
    }
    if (amount != 0) {
      attribute.addModifier(new AttributeModifier(key, amount, how, EquipmentSlotGroup.ANY));
    }
  }
}
