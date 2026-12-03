package art.arcane.adapt.api.internal;

import art.arcane.adapt.api.player.PlayerSection;
import art.arcane.adapt.api.policy.AdaptPolicies;
import art.arcane.adapt.api.policy.PlayerSuspension;
import art.arcane.adapt.api.policy.SkillAccess;
import org.jetbrains.annotations.ApiStatus;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Predicate;
import java.util.function.ToIntFunction;

/** The policies registered through {@link AdaptPolicies}. The engine asks them on its hot paths. */
@ApiStatus.Internal
public final class PolicyHooks {
  private static final List<PlayerSuspension> SUSPENSIONS = new CopyOnWriteArrayList<>();
  private static final List<SkillAccess> SKILL_ACCESS = new CopyOnWriteArrayList<>();
  private static final List<PowerBonus<?>> POWER_BONUSES = new CopyOnWriteArrayList<>();

  private PolicyHooks() {
  }

  public static AdaptPolicies.Registration suspension(PlayerSuspension policy) {
    return add(SUSPENSIONS, policy);
  }

  public static AdaptPolicies.Registration skillAccess(SkillAccess policy) {
    return add(SKILL_ACCESS, policy);
  }

  public static <T> AdaptPolicies.Registration powerBonus(PlayerSection<T> section, ToIntFunction<? super T> bonus) {
    return add(POWER_BONUSES, new PowerBonus<>(Objects.requireNonNull(section, "section"),
        Objects.requireNonNull(bonus, "bonus")));
  }

  /** The power all bonuses add for the player whose sections {@code player} reads. A bonus that throws adds none. */
  public static int powerBonus(Sections player) {
    long total = 0L;
    for (PowerBonus<?> bonus : POWER_BONUSES) {
      try {
        total += bonus.read(player);
      } catch (RuntimeException failure) {
        // Skipped like any other policy that throws.
      }
    }
    return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, total));
  }

  /** True when a suspension answers true. A policy that throws does not suspend. */
  public static boolean anySuspension(Predicate<PlayerSuspension> test) {
    for (PlayerSuspension policy : SUSPENSIONS) {
      if (ask(policy, test, false)) {
        return true;
      }
    }
    return false;
  }

  /** False when a skill access policy answers false; stops at the first. A policy that throws allows. */
  public static boolean allSkillAccess(Predicate<SkillAccess> test) {
    for (SkillAccess policy : SKILL_ACCESS) {
      if (!ask(policy, test, true)) {
        return false;
      }
    }
    return true;
  }

  /** Like {@link #allSkillAccess}, but asks every policy, for callbacks that act as well as answer. */
  public static boolean everySkillAccess(Predicate<SkillAccess> test) {
    boolean allowed = true;
    for (SkillAccess policy : SKILL_ACCESS) {
      allowed &= ask(policy, test, true);
    }
    return allowed;
  }

  /** True when a skill access policy answers true. A policy that throws answers false. */
  public static boolean anySkillAccess(Predicate<SkillAccess> test) {
    for (SkillAccess policy : SKILL_ACCESS) {
      if (ask(policy, test, false)) {
        return true;
      }
    }
    return false;
  }

  /** A player's addon data sections. */
  public interface Sections {
    <T> T section(PlayerSection<T> section);
  }

  private record PowerBonus<T>(PlayerSection<T> section, ToIntFunction<? super T> bonus) {
    int read(Sections player) {
      return bonus.applyAsInt(player.section(section));
    }
  }

  private static <T> AdaptPolicies.Registration add(List<T> hooks, T hook) {
    Objects.requireNonNull(hook, "policy");
    hooks.add(hook);
    return () -> hooks.remove(hook);
  }

  private static <T> boolean ask(T hook, Predicate<T> test, boolean fallback) {
    try {
      return test.test(hook);
    } catch (RuntimeException failure) {
      return fallback;
    }
  }
}
