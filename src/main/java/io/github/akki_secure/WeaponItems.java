package io.github.akki_secure;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class WeaponItems {

  private final NamespacedKey kindKey;

  public WeaponItems(Plugin plugin) {
    this.kindKey = new NamespacedKey(plugin, "kind");
  }

  public ItemStack create(ItemKind kind) {
    ItemStack item = new ItemStack(kind.material(), kind.giveAmount());
    ItemMeta meta = item.getItemMeta();
    meta.setItemName(kind.displayName());
    meta.setUnbreakable(true);
    meta.getPersistentDataContainer().set(kindKey, PersistentDataType.STRING, kind.id());
    item.setItemMeta(meta);
    return item;
  }
}
