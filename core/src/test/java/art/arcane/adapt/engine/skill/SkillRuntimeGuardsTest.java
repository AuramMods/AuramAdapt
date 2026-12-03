package art.arcane.adapt.engine.skill;

import art.arcane.adapt.api.content.Skill;
import art.arcane.adapt.api.policy.AdaptPolicies;
import art.arcane.adapt.api.policy.SkillAccess;
import art.arcane.adapt.engine.world.AdaptPlayer;
import art.arcane.adapt.platform.entity.PlayerRef;
import art.arcane.adapt.platform.value.Id;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SkillRuntimeGuardsTest {
  @Test
  void runtimePlayersRequireTheCurrentReadyProfile() {
    PlayerRef player = mock(PlayerRef.class);
    PlayerRef otherPlayer = mock(PlayerRef.class);
    AdaptPlayer adaptPlayer = mock(AdaptPlayer.class);
    when(adaptPlayer.isRuntimeReady()).thenReturn(true);
    when(adaptPlayer.getPlayer()).thenReturn(player);
    when(player.isOnline()).thenReturn(true);
    when(otherPlayer.isOnline()).thenReturn(true);

    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(player, adaptPlayer)).isTrue();
    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(otherPlayer, adaptPlayer)).isFalse();
    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(player, null)).isFalse();
    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(null, adaptPlayer)).isFalse();

    when(player.isOnline()).thenReturn(false);
    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(player, adaptPlayer)).isFalse();
    when(player.isOnline()).thenReturn(true);

    when(adaptPlayer.isRuntimeReady()).thenReturn(false);
    assertThat(SkillRuntimeGuards.isReadyRuntimePlayer(player, adaptPlayer)).isFalse();
  }

  @Test
  void xpGrantsRequirePositiveFiniteAmounts() {
    assertThat(SkillRuntimeGuards.isValidXp(1D)).isTrue();
    assertThat(SkillRuntimeGuards.isValidXp(Double.MIN_VALUE)).isTrue();
    assertThat(SkillRuntimeGuards.isValidXp(0D)).isFalse();
    assertThat(SkillRuntimeGuards.isValidXp(-1D)).isFalse();
    assertThat(SkillRuntimeGuards.isValidXp(Double.NaN)).isFalse();
    assertThat(SkillRuntimeGuards.isValidXp(Double.POSITIVE_INFINITY)).isFalse();
    assertThat(SkillRuntimeGuards.isValidXp(Double.NEGATIVE_INFINITY)).isFalse();
  }

  @Test
  void aSkillAccessPolicyDeniesUseEvenToOperators() {
    PlayerRef player = mock(PlayerRef.class);
    when(player.isOp()).thenReturn(true);
    Skill<?> skill = mock(Skill.class);
    Id id = Id.of("auram", "draconic");
    when(skill.getId()).thenReturn(id);
    AdaptPolicies.Registration denying = AdaptPolicies.skillAccess(new SkillAccess() {
      @Override
      public boolean canUse(PlayerRef who, Id candidate) {
        return !candidate.equals(id);
      }
    });
    try {
      assertThat(SkillRuntimeGuards.hasUsePermission(player, skill)).isFalse();
    } finally {
      denying.remove();
    }
  }
}
