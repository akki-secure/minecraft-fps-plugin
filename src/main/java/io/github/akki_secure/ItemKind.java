package io.github.akki_secure;

import org.bukkit.Material;

public enum ItemKind {
  VOLT("volt", "ヴォルト", Material.IRON_HOE, 1),
  MAGAZINE("volt_magazine", "ヴォルトの弾倉", Material.IRON_NUGGET, 3);

  private final String id;
  private final String displayName;
  private final Material material;
  private final int giveAmount;

  ItemKind(String id, String displayName, Material material, int giveAmount) {
    this.id = id;
    this.displayName = displayName;
    this.material = material;
    this.giveAmount = giveAmount;
  }

  public String id() {
    return id;
  }

  public String displayName() {
    return displayName;
  }

  public Material material() {
    return material;
  }

  public int giveAmount() {
    return giveAmount;
  }
}
