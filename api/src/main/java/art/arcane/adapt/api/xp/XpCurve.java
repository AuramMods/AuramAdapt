package art.arcane.adapt.api.xp;

import org.jetbrains.annotations.ApiStatus;

/**
 * A level curve an addon supplies, registered through {@link XpCurves} and chosen with the {@code addonXpCurve}
 * setting. Adapt clamps both answers to its level cap and falls back to its own curve on a non-finite answer.
 */
@ApiStatus.Experimental
public interface XpCurve {
  /** The total XP that reaches {@code level}. Must not decrease as the level rises. */
  double xpForLevel(double level);

  /**
   * The level {@code xp} reaches, at most {@code maximumLevel}. A curve may answer whole levels; Adapt then reports
   * progress through a level from {@link #xpForLevel} of it and the next.
   */
  double levelForXp(double xp, int maximumLevel);
}
