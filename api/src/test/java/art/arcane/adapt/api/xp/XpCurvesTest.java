package art.arcane.adapt.api.xp;

import art.arcane.adapt.api.internal.CurveHooks;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class XpCurvesTest {
  private static XpCurve flat(double perLevel) {
    return new XpCurve() {
      @Override
      public double xpForLevel(double level) {
        return perLevel * level;
      }

      @Override
      public double levelForXp(double xp, int maximumLevel) {
        return Math.min(maximumLevel, xp / perLevel);
      }
    };
  }

  @Test
  void curvesAreFoundByNameIgnoringCaseUntilRemoved() {
    XpCurve curve = flat(10);
    XpCurves.Registration registration = XpCurves.register("Steady", curve);
    try {
      assertThat(CurveHooks.find(" steady ")).isSameAs(curve);
      assertThat(CurveHooks.find("other")).isNull();
      assertThat(CurveHooks.find("")).isNull();
      assertThat(CurveHooks.find(null)).isNull();
    } finally {
      registration.remove();
    }
    assertThat(CurveHooks.find("steady")).isNull();
  }

  @Test
  void removingAReplacedCurveKeepsItsReplacement() {
    XpCurves.Registration first = XpCurves.register("steady", flat(10));
    XpCurve second = flat(20);
    XpCurves.Registration replacing = XpCurves.register("steady", second);
    try {
      first.remove();
      assertThat(CurveHooks.find("steady")).isSameAs(second);
    } finally {
      replacing.remove();
    }
  }

  @Test
  void aCurveNeedsAName() {
    assertThatThrownBy(() -> XpCurves.register(" ", flat(10))).isInstanceOf(IllegalArgumentException.class);
  }
}
