package io.github.akki_secure;

public enum ReloadRule {
  START,
  FULL,
  NO_MAGAZINE;

  public static ReloadRule decide(Ammo ammo, boolean hasMagazine) {
    if (ammo.rounds() >= Ammo.CAPACITY) {
      return FULL;
    }
    return hasMagazine ? START : NO_MAGAZINE;
  }
}
