package io.github.akki_secure;

import java.util.List;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.components.CustomModelDataComponent;
import org.bukkit.inventory.meta.components.SwingAnimationComponent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.Plugin;

public final class WeaponItems {

  private final NamespacedKey kindKey;
  private final NamespacedKey ammoKey;

  public WeaponItems(Plugin plugin) {
    this.kindKey = new NamespacedKey(plugin, "kind");
    this.ammoKey = new NamespacedKey(plugin, "ammo");
  }

  public ItemStack create(ItemKind kind) {
    ItemStack item = new ItemStack(kind.material(), kind.giveAmount());
    ItemMeta meta = item.getItemMeta();
    meta.setItemName(kind.displayName());
    meta.setUnbreakable(true);
    CustomModelDataComponent modelData = meta.getCustomModelDataComponent();
    modelData.setStrings(List.of(kind.id()));
    meta.setCustomModelDataComponent(modelData);
    meta.getPersistentDataContainer().set(kindKey, PersistentDataType.STRING, kind.id());
    if (kind == ItemKind.VOLT) {
      SwingAnimationComponent swing = meta.getSwingAnimation();
      swing.setType(SwingAnimationComponent.Type.NONE);
      meta.setSwingAnimation(swing);
    }
    item.setItemMeta(meta);
    if (kind == ItemKind.VOLT) {
      writeAmmo(item, Ammo.full());
    }
    return item;
  }

  public boolean isVolt(ItemStack item) {
    return isKind(item, ItemKind.VOLT);
  }

  public boolean isMagazine(ItemStack item) {
    return isKind(item, ItemKind.MAGAZINE);
  }

  private boolean isKind(ItemStack item, ItemKind expected) {
    if (item == null || !item.hasItemMeta()) {
      return false;
    }
    String kind =
        item.getItemMeta().getPersistentDataContainer().get(kindKey, PersistentDataType.STRING);
    return expected.id().equals(kind);
  }

  public Ammo readAmmo(ItemStack item) {
    int rounds =
        item.getItemMeta()
            .getPersistentDataContainer()
            .getOrDefault(ammoKey, PersistentDataType.INTEGER, Ammo.CAPACITY);
    return new Ammo(rounds);
  }

  public void writeAmmo(ItemStack item, Ammo ammo) {
    ItemMeta meta = item.getItemMeta();
    meta.getPersistentDataContainer().set(ammoKey, PersistentDataType.INTEGER, ammo.rounds());
    item.setItemMeta(meta);
  }
}
