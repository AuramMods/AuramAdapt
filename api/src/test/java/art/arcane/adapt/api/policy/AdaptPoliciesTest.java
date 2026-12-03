package art.arcane.adapt.api.policy;

import art.arcane.adapt.api.TestStubs;
import art.arcane.adapt.api.internal.PolicyHooks;
import art.arcane.adapt.api.player.PlayerSection;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.value.Id;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptPoliciesTest {
  private static final Id SKILL = Id.of("auram", "draconic");
  private final List<AdaptPolicies.Registration> registered = new ArrayList<>();
  private final PlayerRef player = TestStubs.stub(PlayerRef.class, Map.of());

  @AfterEach
  void remove() {
    registered.forEach(AdaptPolicies.Registration::remove);
  }

  @Test
  void withNoPoliciesEveryoneHasEverySkill() {
    assertThat(AdaptPolicies.suspended(player)).isFalse();
    assertThat(AdaptPolicies.canUse(player, SKILL)).isTrue();
    assertThat(AdaptPolicies.canEarn(player, SKILL)).isTrue();
    assertThat(AdaptPolicies.credits(player, SKILL)).isTrue();
    assertThat(AdaptPolicies.alwaysListed(SKILL)).isFalse();
  }

  @Test
  void anySuspensionSuspendsUntilItIsRemoved() {
    registered.add(AdaptPolicies.suspension(candidate -> false));
    AdaptPolicies.Registration suspending = AdaptPolicies.suspension(candidate -> candidate == player);

    assertThat(AdaptPolicies.suspended(player)).isTrue();
    assertThat(AdaptPolicies.suspended(null)).isFalse();
    suspending.remove();
    suspending.remove();
    assertThat(AdaptPolicies.suspended(player)).isFalse();
  }

  @Test
  void earningFollowsUseUnlessAPolicySaysOtherwise() {
    registered.add(AdaptPolicies.skillAccess(new SkillAccess() {
      @Override
      public boolean canUse(PlayerRef who, Id skill) {
        return false;
      }
    }));
    assertThat(AdaptPolicies.canUse(player, SKILL)).isFalse();
    assertThat(AdaptPolicies.canEarn(player, SKILL)).isFalse();

    remove();
    registered.clear();
    registered.add(AdaptPolicies.skillAccess(new SkillAccess() {
      @Override
      public boolean canUse(PlayerRef who, Id skill) {
        return false;
      }

      @Override
      public boolean canEarn(PlayerRef who, Id skill) {
        return true;
      }
    }));
    assertThat(AdaptPolicies.canUse(player, SKILL)).isFalse();
    assertThat(AdaptPolicies.canEarn(player, SKILL)).isTrue();
  }

  @Test
  void everyPolicyHearsACreditEvenAfterOneWithholdsIt() {
    List<String> heard = new ArrayList<>();
    registered.add(AdaptPolicies.skillAccess(credits(heard, "first", false)));
    registered.add(AdaptPolicies.skillAccess(credits(heard, "second", true)));

    assertThat(AdaptPolicies.credits(player, SKILL)).isFalse();
    assertThat(heard).containsExactly("first", "second");
  }

  @Test
  void aPolicyThatThrowsIsSkipped() {
    registered.add(AdaptPolicies.suspension(candidate -> {
      throw new IllegalStateException("broken");
    }));
    registered.add(AdaptPolicies.skillAccess(new SkillAccess() {
      @Override
      public boolean canUse(PlayerRef who, Id skill) {
        throw new IllegalStateException("broken");
      }

      @Override
      public boolean alwaysListed(Id skill) {
        throw new IllegalStateException("broken");
      }
    }));

    assertThat(AdaptPolicies.suspended(player)).isFalse();
    assertThat(AdaptPolicies.canUse(player, SKILL)).isTrue();
    assertThat(AdaptPolicies.alwaysListed(SKILL)).isFalse();
  }

  @Test
  void powerBonusesAddWhatEachReadsFromItsSection() {
    PlayerSection<int[]> quests = section();
    PlayerSection<int[]> broken = section();
    PolicyHooks.Sections player = new PolicyHooks.Sections() {
      @Override
      @SuppressWarnings("unchecked")
      public <T> T section(PlayerSection<T> section) {
        if (section == broken) {
          throw new IllegalStateException("unreadable");
        }
        return (T) new int[] {section == quests ? 3 : 0};
      }
    };
    assertThat(PolicyHooks.powerBonus(player)).isZero();

    registered.add(AdaptPolicies.powerBonus(quests, rewards -> rewards[0]));
    registered.add(AdaptPolicies.powerBonus(quests, rewards -> Integer.MAX_VALUE));
    registered.add(AdaptPolicies.powerBonus(broken, rewards -> 100));
    assertThat(PolicyHooks.powerBonus(player)).isEqualTo(Integer.MAX_VALUE);

    registered.remove(1).remove();
    assertThat(PolicyHooks.powerBonus(player)).isEqualTo(3);
  }

  @SuppressWarnings("unchecked")
  private static PlayerSection<int[]> section() {
    return TestStubs.stub(PlayerSection.class, Map.of());
  }

  private static SkillAccess credits(List<String> heard, String name, boolean answer) {
    return new SkillAccess() {
      @Override
      public boolean credits(PlayerRef who, Id skill) {
        heard.add(name);
        return answer;
      }
    };
  }
}
