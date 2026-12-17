package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Vec3;

/** The shapes every Chronos cue is drawn from, so the skill keeps one look: clock faces, sand and afterimages. */
final class ChronosArt {
    static final String RING = "adapt:chrono_ring";
    static final String TICK = "adapt:clock_tick";
    static final String SAND = "adapt:sand_grain";
    static final String GHOST = "adapt:afterimage";
    static final String RUNE = "adapt:rune_line";
    /** How fast loose sand falls, in blocks per tick. */
    private static final double SAND_FALL = 0.07D;

    private ChronosArt() {
    }

    /**
     * A brush for one of Chronos's sprites; skill-tinted ones take the skill colour from the palette. The chrono ring
     * sprite is a large ground decal, so rings and shells built point by point draw with the small clock tick instead.
     */
    static CueKit.Brush sprite(CueKit k, String particle) {
        return k.brush(RING.equals(particle) ? TICK : particle);
    }

    /** A steady clock at the anchor: a tick and a lower tock by turns, one every {@code period} ticks after the first. */
    static void clock(CueKit k, int period, double volume) {
        if (k.age() == 0 || k.age() % period != 0) {
            return;
        }
        boolean tock = (k.age() / period) % 2 == 0;
        k.sound("minecraft:block.lever.click", volume, tock ? 1.25D : 1.7D);
        k.sound("minecraft:block.note_block.hat", volume * 0.7D, tock ? 1.2D : 1.6D);
    }

    /** A clock's chime at the anchor: a struck bell under a bright note, for a start or an end. */
    static void chime(CueKit k, double volume, double pitch) {
        k.sound("minecraft:block.bell.use", volume * 0.5D, pitch);
        k.sound("minecraft:block.note_block.chime", volume, pitch);
    }

    /** {@code count} sand grains loosened around {@code from}, falling as if under their own weight. */
    static void sandFall(CueKit k, Vec3 from, int count, double spread) {
        CueKit.Brush sand = k.brush(SAND);
        int total = k.count(count);
        for (int grain = 0; grain < total; grain++) {
            k.point(sand, from.add(k.gauss(spread), k.gauss(spread * 0.5D), k.gauss(spread)),
                    new Vec3(k.gauss(0.01D), -SAND_FALL * (0.6D + k.random().nextDouble() * 0.6D), k.gauss(0.01D)));
        }
    }

    /** The cue's path from its anchor, as the {@code dx}, {@code dy}, {@code dz} numbers the server sends. */
    static Vec3 path(CueKit k) {
        return new Vec3(k.number("dx", 0.0D), k.number("dy", 0.0D), k.number("dz", 0.0D));
    }

    /** The level unit vector at {@code degrees}, in the same turn the clock hands use. */
    static Vec3 spoke(double degrees) {
        double angle = Math.toRadians(degrees);
        return new Vec3(Math.cos(angle), 0.0D, Math.sin(angle));
    }
}
