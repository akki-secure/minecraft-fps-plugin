package io.github.akki_secure;

import java.util.List;
import java.util.stream.Collectors;

public final class DebuffText {

  private DebuffText() {}

  public static String render(List<Debuff> debuffs) {
    return debuffs.stream()
        .map(debuff -> debuff.color() + debuff.label())
        .collect(Collectors.joining(" "));
  }
}
