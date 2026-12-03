package art.arcane.adapt.engine.xp;

import art.arcane.adapt.AdaptConfig;
import art.arcane.adapt.AdaptTestBase;
import art.arcane.adapt.api.xp.XpCurve;
import art.arcane.adapt.api.xp.XpCurves;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class AddonXpCurveTest extends AdaptTestBase {
  private static final XpCurve HUNDREDS = new XpCurve() {
    @Override
    public double xpForLevel(double level) {
      return 100D * level;
    }

    @Override
    public double levelForXp(double xp, int maximumLevel) {
      return Math.min(maximumLevel, Math.floor(xp / 100D));
    }
  };

  @Test
  void theCurveTheSettingNamesReplacesTheConfiguredOneWhileRegistered() throws Exception {
    AdaptConfig config = AdaptConfig.get();
    Field setting = AdaptConfig.class.getDeclaredField("addonXpCurve");
    setting.setAccessible(true);
    Object previous = setting.get(config);
    NewtonCurve configured = config.getXpCurve().getCurve();
    try {
      setting.set(config, "Hundreds");
      assertThat(XP.curve()).isSameAs(configured);

      XpCurves.Registration registration = XpCurves.register("hundreds", HUNDREDS);
      try {
        assertThat(XP.curve()).isNotSameAs(configured).isSameAs(XP.curve());
        assertThat(XP.getXpForLevel(3D)).isEqualTo(300D);
        assertThat(XP.getLevelForXp(250D)).isEqualTo(2D);
      } finally {
        registration.remove();
      }
      assertThat(XP.curve()).isSameAs(configured);
    } finally {
      setting.set(config, previous);
    }
  }

  @Test
  void aCurveOfWholeLevelsStillReportsProgressThroughTheLevel() throws Exception {
    AdaptConfig config = AdaptConfig.get();
    Field setting = AdaptConfig.class.getDeclaredField("addonXpCurve");
    setting.setAccessible(true);
    Object previous = setting.get(config);
    XpCurves.Registration registration = XpCurves.register("hundreds", HUNDREDS);
    try {
      setting.set(config, "hundreds");
      assertThat(XP.getLevelProgress(250D, XP.getLevelForXp(250D))).isCloseTo(0.5D, within(1e-9));
      assertThat(XP.getLevelProgress(200D, XP.getLevelForXp(200D))).isZero();
    } finally {
      registration.remove();
      setting.set(config, previous);
    }
    assertThat(XP.getLevelProgress(0D, 2.25D)).isCloseTo(0.25D, within(1e-9));
  }
}
