package io.github.akki_secure;

import org.bukkit.event.inventory.ClickType;

public enum AttachRule {
  ATTACH,
  DETACH,
  IGNORE,
  PASS;

  public static AttachRule decide(
      ClickType click,
      boolean cursorEmpty,
      boolean cursorPart,
      boolean targetVolt,
      boolean samePartAttached,
      boolean anyPartAttached) {
    if (!targetVolt || (click != ClickType.LEFT && click != ClickType.RIGHT)) {
      return PASS;
    }
    if (cursorPart && samePartAttached) {
      return IGNORE;
    }
    if (cursorPart && click == ClickType.LEFT) {
      return ATTACH;
    }
    if (cursorEmpty && anyPartAttached && click == ClickType.RIGHT) {
      return DETACH;
    }
    return PASS;
  }
}
