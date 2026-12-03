package art.arcane.adapt.api.policy;

import art.arcane.adapt.api.internal.PolicyHooks;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.value.Id;
import org.jetbrains.annotations.ApiStatus;

/**
 * Server policies that change who Adapt applies to. Registrations outlive restarts of Adapt's core, like ability
 * hooks; keep the returned {@link Registration} to remove one. A policy that throws is skipped.
 */
@ApiStatus.Experimental
public final class AdaptPolicies {
  private AdaptPolicies() {
  }

  public static Registration suspension(PlayerSuspension policy) {
    return PolicyHooks.suspension(policy);
  }

  public static Registration skillAccess(SkillAccess policy) {
    return PolicyHooks.skillAccess(policy);
  }

  /** Whether any {@link PlayerSuspension} suspends the player. */
  public static boolean suspended(PlayerRef player) {
    return player != null && PolicyHooks.anySuspension(policy -> policy.suspended(player));
  }

  /** Whether every {@link SkillAccess} policy lets the player use the skill. */
  public static boolean canUse(PlayerRef player, Id skill) {
    return PolicyHooks.allSkillAccess(policy -> policy.canUse(player, skill));
  }

  /** Whether every {@link SkillAccess} policy lets the skill's gameplay XP reach the player: it can use or earn it. */
  public static boolean canEarn(PlayerRef player, Id skill) {
    return PolicyHooks.allSkillAccess(policy -> policy.canUse(player, skill) || policy.canEarn(player, skill));
  }

  /** Whether every {@link SkillAccess} policy lets XP be credited to the skill now; each policy is asked. */
  public static boolean credits(PlayerRef player, Id skill) {
    return PolicyHooks.everySkillAccess(policy -> policy.credits(player, skill));
  }

  /** Whether any {@link SkillAccess} policy lists the skill before progress. */
  public static boolean alwaysListed(Id skill) {
    return skill != null && PolicyHooks.anySkillAccess(policy -> policy.alwaysListed(skill));
  }

  /** A registered policy; keep it to remove the policy again. */
  @ApiStatus.NonExtendable
  public interface Registration {
    /** Removes the policy. Safe to call twice. */
    void remove();
  }
}
