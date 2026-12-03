package art.arcane.adapt.api.client;

import org.jetbrains.annotations.ApiStatus;

import java.util.Objects;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

/** Optional client appearance overrides. */
@ApiStatus.Experimental
public record UiAppearance(Predicate<String> texturedChrome, IntUnaryOperator textColor) {
  public static final UiAppearance DEFAULT = new UiAppearance(name -> true, IntUnaryOperator.identity());

  /**
   * @param texturedChrome receives the base kit piece name; false selects Adapt's flat fallback
   * @param textColor maps the base ARGB of plain and wrapped text, before any inline legacy colors
   */
  public UiAppearance {
    Objects.requireNonNull(texturedChrome, "texturedChrome");
    Objects.requireNonNull(textColor, "textColor");
  }
}
