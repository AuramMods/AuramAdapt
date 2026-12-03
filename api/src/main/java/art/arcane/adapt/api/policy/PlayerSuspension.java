package art.arcane.adapt.api.policy;

import art.arcane.adapt.platform.entity.PlayerRef;
import org.jetbrains.annotations.ApiStatus;

/**
 * Pauses Adapt for a player, for example while they are somewhere skills should not work; registered through
 * {@link AdaptPolicies#suspension}. A suspended player's profile does not tick, earns no XP and uses no adaptations,
 * passive or active. Their progress is kept and everything resumes once no policy suspends them.
 */
@ApiStatus.Experimental
@FunctionalInterface
public interface PlayerSuspension {
  /** Called often, on the player's thread; keep it cheap. */
  boolean suspended(PlayerRef player);
}
