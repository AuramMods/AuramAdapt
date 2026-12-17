package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.api.fx.FxArgs;
import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.fx.ParticleSpec;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NetherCuesTest {
    private static final Vec3 ANCHOR = new Vec3(10.0D, 64.0D, 10.0D);
    private static final int FIELD_TICKS = 60;

    private record Drawn(ParticleSpec spec, Vec3 at, Vec3 velocity) {
    }

    private static final class Recorder implements CueKit.Sink {
        private final List<Drawn> drawn = new ArrayList<>();
        private double density = 1.0D;
        private Vec3 look = new Vec3(0.0D, -0.8D, 0.6D);

        @Override
        public void particle(ParticleSpec spec, boolean forced, double x, double y, double z, double vx, double vy, double vz) {
            drawn.add(new Drawn(spec, new Vec3(x, y, z), new Vec3(vx, vy, vz)));
        }

        @Override
        public void sound(Id sound, Vec3 at, float volume, float pitch) {
        }

        @Override
        public boolean known(Id particle) {
            return true;
        }

        @Override
        public double density() {
            return density;
        }

        @Override
        public Vec3 motion(int entityId) {
            return Vec3.ZERO;
        }

        @Override
        public Vec3 look(int entityId) {
            return look;
        }

        @Override
        public Vec3 position(UUID entity) {
            return null;
        }

        @Override
        public boolean firstPersonActor(int entityId, Vec3 anchor) {
            return false;
        }
    }

    private static final double RADIUS = 3.0D;

    private static Recorder hour(int age, double density) {
        Recorder recorder = new Recorder();
        recorder.density = density;
        FxArgs args = FxArgs.builder().number("radius", RADIUS).integer("ticks", FIELD_TICKS).build();
        NetherCues.witheringHour(new CueKit(recorder, age, 1, true, ANCHOR, args, 7, Id.adapt("nether"), new Random(age)));
        return recorder;
    }

    private static int particles(int from, int until, double density) {
        int total = 0;
        for (int age = from; age < until; age++) {
            total += hour(age, density).drawn.size();
        }
        return total;
    }

    @Test
    void witheringHourStopsDrawingBeforeTheFieldEnds() {
        for (int age = FIELD_TICKS - NetherCues.HOUR_TAIL; age < FIELD_TICKS + 5; age++) {
            Recorder look = hour(age, 1.0D);
            assertTrue(look.drawn.isEmpty(), "tick " + age);
        }
    }

    @Test
    void witheringHourScalesItsMotesWithTheParticleSetting() {
        assertTrue(particles(0, FIELD_TICKS, 0.25D) < particles(0, FIELD_TICKS, 1.0D));
    }

    @Test
    void witheringHourStaysInsideTheField() {
        for (int age = 0; age < FIELD_TICKS; age++) {
            for (Drawn drawn : hour(age, 1.0D).drawn) {
                assertTrue(drawn.at().subtract(ANCHOR).length() <= RADIUS + 0.61D, "tick " + age);
                assertTrue(drawn.at().y() >= ANCHOR.y());
            }
        }
    }

    private static List<Drawn> launch(int age) {
        Recorder recorder = new Recorder();
        NetherCues.skullLaunch(new CueKit(recorder, age, NetherCues.LAUNCH_TICKS, false, ANCHOR, FxArgs.EMPTY, 7,
                Id.adapt("nether"), new Random(3L)));
        return recorder.drawn;
    }

    @Test
    void skullLaunchBlastsAwayFromTheThrow() {
        List<Drawn> burst = launch(0);
        Vec3 sum = Vec3.ZERO;
        for (Drawn drawn : burst) {
            assertFalse(drawn.spec().type().equals(Id.minecraft("explosion")));
            sum = sum.add(drawn.velocity());
        }
        assertFalse(burst.isEmpty());
        assertTrue(sum.z() < 0.0D, "the burst goes back along the throw");
        assertTrue(sum.y() < 0.0D, "and down");
        assertEquals(0.0D, sum.x() / burst.size(), 0.05D);
    }

    @Test
    void skullLaunchLeavesAWakeAfterTheBurst() {
        for (int age = 1; age < NetherCues.LAUNCH_TICKS - 1; age++) {
            assertFalse(launch(age).isEmpty(), "tick " + age);
        }
    }
}
