package art.arcane.adapt.api.client;

import org.jetbrains.annotations.ApiStatus;

/** The client Insight readout's expansion and collapse durations in milliseconds. */
@ApiStatus.Experimental
public record InsightFocusTiming(long expandMillis, long collapseMillis) {
  public static final InsightFocusTiming DEFAULT = new InsightFocusTiming(140L, 140L);

  public InsightFocusTiming {
    if (expandMillis <= 0L || collapseMillis <= 0L) {
      throw new IllegalArgumentException("Insight focus durations must be positive");
    }
  }

  public long duration(boolean focused) {
    return focused ? expandMillis : collapseMillis;
  }
}
