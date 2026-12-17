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

class GolemancyCuesTest {
    private static final Vec3 ANCHOR = new Vec3(10, 64, 10);

    private record Drawn(ParticleSpec spec, Vec3 at, Vec3 velocity) {
    }

    private static final class Recorder implements CueKit.Sink {
        private final List<Drawn> drawn = new ArrayList<>();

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
            return 1.0D;
        }

        @Override
        public Vec3 motion(int entityId) {
            return null;
        }

        @Override
        public Vec3 look(int entityId) {
            return null;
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

    private static CueKit kit(Recorder sink, int age, int lifetime, FxArgs args) {
        return new CueKit(sink, age, lifetime, false, ANCHOR, args, -1, Id.adapt("golemancy"), new Random(5));
    }

    @Test
    void frostShatterFollowsTheStruckFaceNotTheFlight() {
        Recorder sink = new Recorder();
        Vec3 flight = new Vec3(0.9D, -0.2D, 0.1D);
        Vec3 ground = Vec3.UP;
        GolemancyCues.frostShatter(kit(sink, 0, 16, FxArgs.builder().vector("direction", flight).vector("normal", ground).build()));

        int splinters = 0;
        for (Drawn drawn : sink.drawn) {
            if (drawn.spec().type().equals(Id.adapt("frost_splinter"))) {
                splinters++;
                assertTrue(drawn.velocity().y() > 0.0D);
            }
        }
        assertEquals(9, splinters);
    }

    @Test
    void frostShatterOnACreatureGuessesTheFace() {
        Recorder sink = new Recorder();
        GolemancyCues.frostShatter(kit(sink, 0, 16, FxArgs.builder().vector("direction", new Vec3(0.9D, -0.2D, 0.1D)).build()));

        assertFalse(sink.drawn.isEmpty());
        for (Drawn drawn : sink.drawn) {
            if (drawn.spec().type().equals(Id.adapt("frost_splinter"))) {
                assertTrue(drawn.velocity().x() < 0.0D);
            }
        }
    }
}
