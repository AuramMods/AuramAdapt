package art.arcane.adapt.engine.adaptation;

import art.arcane.adapt.api.policy.AdaptPolicies;
import art.arcane.adapt.platform.entity.PlayerRef;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;

class AdaptationSuspensionTest {
  @Test
  void aSuspendedPlayerHasNoActiveAdaptationLevels() {
    PlayerRef player = mock(PlayerRef.class);
    assertThat(AdaptationRuntimeGuards.canEvaluateActiveLevel(player, false)).isTrue();

    AdaptPolicies.Registration suspension = AdaptPolicies.suspension(candidate -> candidate == player);
    try {
      assertThat(AdaptationRuntimeGuards.canEvaluateActiveLevel(player, false)).isFalse();
      assertThat(AdaptationRuntimeGuards.canEvaluateActiveLevel(mock(PlayerRef.class), false)).isTrue();
    } finally {
      suspension.remove();
    }
    assertThat(AdaptationRuntimeGuards.canEvaluateActiveLevel(player, false)).isTrue();
  }
}
