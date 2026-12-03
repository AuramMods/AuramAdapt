package art.arcane.adapt.api.policy;

import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.value.Id;
import org.jetbrains.annotations.ApiStatus;

/**
 * Decides which players have a skill, on top of Adapt's permission nodes; registered through
 * {@link AdaptPolicies#skillAccess}. Every registered policy must allow an action for it to happen. Operators and
 * debug mode do not bypass a policy. Each method defaults to allowing, so a policy overrides only what it governs.
 */
@ApiStatus.Experimental
public interface SkillAccess {
  /** Whether the player has the skill: can open it, learn and use its adaptations, and see it listed. */
  default boolean canUse(PlayerRef player, Id skill) {
    return true;
  }

  /**
   * Whether the skill's gameplay, and the XP it awards, still reaches a player this policy denies through
   * {@link #canUse}, so a skill can be earned into before the player has it. Asked only when {@code canUse} answers
   * false; Adapt's permission node still applies.
   */
  default boolean canEarn(PlayerRef player, Id skill) {
    return false;
  }

  /**
   * Called once XP is about to be credited to the skill, after {@code SkillXpEvent} listeners. Returning false
   * withholds it. A policy can grant the skill here, so the first XP a player earns also unlocks it.
   */
  default boolean credits(PlayerRef player, Id skill) {
    return true;
  }

  /**
   * Whether the skills page lists the skill for every player who {@linkplain #canUse can use} it, before they make
   * any progress. Adapt otherwise lists a skill once the player has progress in it.
   */
  default boolean alwaysListed(Id skill) {
    return false;
  }
}
