package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** The shapes every Rift cue is drawn from, so the skill keeps one look: tears, cracks, shards, threads and rings. */
final class RiftArt {
    static final String SHARD = "adapt:rift_shard";
    static final String MOTE = "adapt:void_mote";
    static final String THREAD = "adapt:thread";
    static final String RIBBON = "adapt:shade_ribbon";
    static final String IMPACT = "adapt:impact_ring";
    static final Rgb VOID = new Rgb(120, 60, 200);

    private RiftArt() {
    }

    /** The cue's path from its anchor (arguments {@code dx}, {@code dy}, {@code dz}), or null when none was sent. */
    static Vec3 path(CueKit k) {
        Vec3 path = new Vec3(k.number("dx", 0.0D), k.number("dy", 0.0D), k.number("dz", 0.0D));
        return path.lengthSquared() < 1.0E-6D ? null : path;
    }

    /** Where the cue's path ends, or the anchor when it has none. */
    static Vec3 pathEnd(CueKit k) {
        Vec3 path = path(k);
        return path == null ? k.anchor() : k.anchor().add(path);
    }

    /** {@code vector} as a unit, or {@code fallback} when it is too short to point anywhere. */
    static Vec3 unit(Vec3 vector, Vec3 fallback) {
        return vector == null || vector.lengthSquared() < 1.0E-6D ? fallback : vector.normalize();
    }

    /** Shards flung from {@code at} along {@code direction} within {@code spread} degrees. */
    static void fling(CueKit k, Vec3 at, Vec3 direction, double spread, int count, double minSpeed, double maxSpeed) {
        k.cone(k.brush(SHARD), at, unit(direction, Vec3.UP), spread, count, minSpeed, maxSpeed);
    }

    static void wave(CueKit k, Vec3 center, double radius, int points, double outward) {
        k.ring(k.brush(SHARD), center, radius, Math.max(3, points / 4), outward, 0.04D);
    }
}
