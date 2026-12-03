package art.arcane.adapt.api.xp;

import art.arcane.adapt.api.internal.CurveHooks;
import org.jetbrains.annotations.ApiStatus;

/**
 * Level curves addons register by name. Server owners pick one with the {@code addonXpCurve} setting; Adapt keeps
 * using its {@code xpCurve} setting while that is blank or names no registered curve.
 */
@ApiStatus.Experimental
public final class XpCurves {
  private XpCurves() {
  }

  /**
   * Registers {@code curve} under {@code name}, which matches the setting ignoring case. A later registration of the
   * same name replaces it.
   */
  public static Registration register(String name, XpCurve curve) {
    return CurveHooks.register(name, curve);
  }

  /** A registered curve; keep it to remove the curve again. */
  @ApiStatus.NonExtendable
  public interface Registration {
    /** Removes the curve. Safe to call twice. */
    void remove();
  }
}
