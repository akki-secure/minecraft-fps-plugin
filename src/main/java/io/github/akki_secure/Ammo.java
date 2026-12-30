package io.github.akki_secure;

public record Ammo(int rounds) {

  public static final int CAPACITY = 30;

  public static Ammo full() {
    return new Ammo(CAPACITY);
  }

  public boolean isEmpty() {
    return rounds <= 0;
  }

  public Ammo consume() {
    return isEmpty() ? this : new Ammo(rounds - 1);
  }

  public String display() {
    return rounds + " / " + CAPACITY;
  }
}
