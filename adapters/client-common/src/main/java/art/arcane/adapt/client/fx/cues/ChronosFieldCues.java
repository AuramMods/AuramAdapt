package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

import java.util.Random;

final class ChronosFieldCues {
    private static final Rgb AMBER_DUST = Rgb.of(0xD9A441);
    private static final Rgb VIOLET = Rgb.of(0xA77BFF);
    private static final Id AMETHYST = Id.minecraft("amethyst_cluster");
    /** Ceiling of a held dome's cue; its anchor ends it first. */
    private static final int HELD = 2400;
    private static final int SAND_FADE_IN = 20;
    private static final int COLLAPSE = 10;
    private static final int STASIS_FADE_IN = 16;
    private static final int STASIS_FADE_OUT = 12;
    private static final double TAU = Math.PI * 2.0D;

    private ChronosFieldCues() {
    }

    static void register(CueSet cues) {
        cues.cue("time_bomb", 12, ChronosFieldCues::timeBomb);
        cues.cue("time_bomb_field", HELD, ChronosFieldCues::timeBombField);
        cues.cue("time_bomb_end", COLLAPSE + 4, ChronosFieldCues::timeBombEnd);
        cues.cue("stasis_cast", 6, ChronosFieldCues::stasisCast);
        cues.cue("stasis_bubble", HELD, ChronosFieldCues::stasisBubble);
        cues.cue("stasis_end", STASIS_FADE_OUT, ChronosFieldCues::stasisEnd);
        cues.silent("field_lattice");
        cues.silent("stasis_shell");
    }

    private static void timeBomb(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.splash_potion.break", 0.4D, 0.8D);
            k.sound("minecraft:block.sand.break", 0.6D, 0.7D);
        }
        if (k.at(3)) {
            k.sound("minecraft:block.note_block.hat", 0.35D, 1.6D);
        }
    }

    private static void timeBombField(CueKit k) {
        double radius = Math.max(1.0D, k.number("radius", 6.0D));
        int age = k.age();
        double fade = CueMotifs.ease((age + 1.0D) / SAND_FADE_IN);
        Vec3 center = k.anchor();
        if (age % 3 == 0 && k.random().nextDouble() < fade) {
            Vec3 at = inside(k.random(), radius * 0.8D);
            k.point(k.dust(AMBER_DUST, 0.6F), center.add(at.x(), Math.max(-0.8D, at.y()), at.z()),
                    new Vec3(0.0D, 0.004D, 0.0D));
        }
        if (k.at(0)) {
            ChronosArt.chime(k, 0.45D, 0.8D);
        }
        ChronosArt.clock(k, 10, 0.4D);
    }

    private static void timeBombEnd(CueKit k) {
        int age = k.age();
        if (age < COLLAPSE) {
            if (age % 3 == 0) {
                k.sound("minecraft:block.note_block.hat", 0.3D, 1.5D + age * 0.05D);
            }
        }
        if (k.at(COLLAPSE)) {
            k.sound("minecraft:block.sand.break", 0.9D, 0.6D);
            ChronosArt.chime(k, 0.5D, 0.5D);
        }
    }

    /** The shard shatters at the centre. */
    private static void stasisCast(CueKit k) {
        if (k.at(0)) {
            k.scatter(k.block(AMETHYST), k.anchor(), 12, 0.2D, 0.12D);
            k.sound("minecraft:block.amethyst_cluster.break", 0.7D, 1.2D);
            k.sound("minecraft:block.respawn_anchor.deplete", 0.4D, 0.7D);
        }
    }

    private static void stasisBubble(CueKit k) {
        double radius = Math.max(0.5D, k.number("radius", 3.0D));
        int age = k.age();
        Vec3 center = k.anchor();
        double fade = CueMotifs.ease((age + 1.0D) / STASIS_FADE_IN);
        int motes = Math.max(4, Math.min(10, (int) Math.round(radius * 1.5D)));
        Random place = new Random(Double.doubleToLongBits(center.x() * 31.0D + center.y() * 17.0D + center.z()));
        CueKit.Brush mote = k.dust(VIOLET, 1.0F);
        for (int index = 0; index < motes; index++) {
            Vec3 at = inside(place, radius * 0.8D);
            if (fade >= 1.0D && (age + index * 5) % 20 == 0) {
                k.point(mote, center.add(at.x(), Math.max(-0.5D, at.y()), at.z()), Vec3.ZERO);
            }
        }
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.resonate", 0.5D, 0.5D);
            ChronosArt.chime(k, 0.35D, 1.2D);
        }
        if (age > 0 && age % 40 == 0) {
            k.sound("minecraft:block.amethyst_block.chime", 0.25D, 0.5D);
        }
        ChronosArt.clock(k, 20, 0.22D);
    }

    private static void stasisEnd(CueKit k) {
        double radius = Math.max(0.5D, k.number("radius", 3.0D));
        Vec3 center = k.anchor();
        if (k.at(0)) {
            CueKit.Brush shard = k.block(AMETHYST);
            int points = Math.max(4, Math.min(8, (int) Math.round(radius * 1.5D)));
            for (int point = 0; point < points; point++) {
                double angle = TAU * point / points;
                k.scatter(shard, center.add(Math.cos(angle) * radius, 0.0D, Math.sin(angle) * radius), 3, 0.15D, 0.08D);
            }
            k.sound("minecraft:block.amethyst_cluster.break", 0.7D, 0.9D);
            k.sound("minecraft:block.glass.break", 0.4D, 1.3D);
            ChronosArt.chime(k, 0.35D, 0.7D);
        }
        if (k.at(3)) {
            k.sound("minecraft:block.amethyst_block.break", 0.4D, 0.7D);
        }
    }

    /** A point spread evenly through a ball of {@code radius} round the origin. */
    private static Vec3 inside(Random random, double radius) {
        double y = random.nextDouble() * 2.0D - 1.0D;
        double angle = random.nextDouble() * TAU;
        double across = Math.sqrt(Math.max(0.0D, 1.0D - y * y));
        double reach = radius * Math.cbrt(random.nextDouble());
        return new Vec3(Math.cos(angle) * across * reach, y * reach, Math.sin(angle) * across * reach);
    }
}
