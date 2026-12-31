package io.github.akki_secure;

public record AimRule(double movement, double sneaking) {

  private static final AimRule NONE = new AimRule(0, 0);
  private static final AimRule PLAIN = new AimRule(-0.3, 0);
  private static final AimRule SCOPED = new AimRule(-0.9, 0.7);

  public static AimRule of(boolean sneaking, boolean holdingVolt, boolean scoped) {
    if (!sneaking || !holdingVolt) {
      return NONE;
    }
    return scoped ? SCOPED : PLAIN;
  }
}
