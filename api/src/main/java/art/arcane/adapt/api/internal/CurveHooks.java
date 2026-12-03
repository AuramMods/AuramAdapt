package art.arcane.adapt.api.internal;

import art.arcane.adapt.api.xp.XpCurve;
import art.arcane.adapt.api.xp.XpCurves;
import org.jetbrains.annotations.ApiStatus;

import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/** The curves registered through {@link XpCurves}. */
@ApiStatus.Internal
public final class CurveHooks {
  private static final Map<String, XpCurve> CURVES = new ConcurrentHashMap<>();

  private CurveHooks() {
  }

  public static XpCurves.Registration register(String name, XpCurve curve) {
    String key = key(Objects.requireNonNull(name, "name"));
    Objects.requireNonNull(curve, "curve");
    if (key.isEmpty()) {
      throw new IllegalArgumentException("A curve needs a name");
    }
    CURVES.put(key, curve);
    return () -> CURVES.remove(key, curve);
  }

  /** The curve registered under {@code name}, or null. */
  public static XpCurve find(String name) {
    return name == null || name.isBlank() ? null : CURVES.get(key(name));
  }

  private static String key(String name) {
    return name.trim().toLowerCase(Locale.ROOT);
  }
}
