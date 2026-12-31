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
  private final NamespacedKey scopeKey;
  private final NamespacedKey lightKey;

  public WeaponItems(Plugin plugin) {
    this.kindKey = new NamespacedKey(plugin, "kind");
    this.ammoKey = new NamespacedKey(plugin, "ammo");
    this.scopeKey = new NamespacedKey(plugin, "scope");
    this.lightKey = new NamespacedKey(plugin, "light");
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

  public ItemKind partOf(ItemStack item) {
    for (ItemKind part : List.of(ItemKind.SCOPE, ItemKind.LIGHT)) {
      if (isKind(item, part)) {
        return part;
      }
    }
    return null;
  }

  public boolean isCasing(ItemStack item) {
    return isKind(item, ItemKind.CASING);
  }

  public boolean hasScope(ItemStack item) {
    return has(item, ItemKind.SCOPE);
  }

  public boolean hasLight(ItemStack item) {
    return has(item, ItemKind.LIGHT);
  }

  public boolean has(ItemStack item, ItemKind part) {
    return isVolt(item)
        && item.getItemMeta()
            .getPersistentDataContainer()
            .getOrDefault(partKey(part), PersistentDataType.BOOLEAN, false);
  }

  public void setPart(ItemStack item, ItemKind part, boolean attached) {
    ItemMeta meta = item.getItemMeta();
    meta.getPersistentDataContainer().set(partKey(part), PersistentDataType.BOOLEAN, attached);
    CustomModelDataComponent modelData = meta.getCustomModelDataComponent();
    modelData.setFlags(
        List.of(
            meta.getPersistentDataContainer()
                .getOrDefault(scopeKey, PersistentDataType.BOOLEAN, false),
            meta.getPersistentDataContainer()
                .getOrDefault(lightKey, PersistentDataType.BOOLEAN, false)));
    meta.setCustomModelDataComponent(modelData);
    item.setItemMeta(meta);
  }

  private NamespacedKey partKey(ItemKind part) {
    return part == ItemKind.LIGHT ? lightKey : scopeKey;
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
