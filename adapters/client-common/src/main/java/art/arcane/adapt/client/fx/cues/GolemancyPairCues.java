package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** The cues of Golemancy's pair abilities: strands between two things, golem dodges, catches, mends and drops. */
final class GolemancyPairCues {
    private static final Rgb SHIELD = Rgb.of(0x7FD6FF);
    private static final Rgb GRIT = Rgb.of(0xB4AA98);
    private static final Rgb STONE = Rgb.of(0x8C8C8C);
    private static final Vec3 DOWN = new Vec3(0.0D, -1.0D, 0.0D);
    private static final double RESTING = 1.0E-4D;

    private GolemancyPairCues() {
    }

    static void register(CueSet cues) {
        cues.cue("climb_catch", 1, GolemancyPairCues::climbCatch);
        cues.cue("formation_block", 1, GolemancyPairCues::formationBlock);
        cues.cue("medic", 12, GolemancyPairCues::medic);
        cues.cue("moss_mend", 12, GolemancyPairCues::mossMend);
        cues.cue("skid", 6, GolemancyPairCues::skid);
        cues.cue("spark_trail", 20, GolemancyPairCues::sparkTrail);
        cues.cue("stone_draw", 18, GolemancyPairCues::stoneDraw);
        cues.silent("tether");
        cues.cue("trophy_glint", 1, GolemancyPairCues::trophyGlint);
    }

    /** The golem's hands bite into the climb: a grip mark at each hand on the surface ahead and grit falling from both. */
    private static void climbCatch(CueKit k) {
        Vec3 ahead = k.heading();
        Vec3 across = CueKit.side(ahead).multiply(0.28D);
        Vec3 chest = k.at(0, 0.75D, 0).add(ahead.multiply(0.35D));
        for (int hand = -1; hand <= 1; hand += 2) {
            Vec3 grip = chest.add(across.multiply(hand));
            k.point(k.brush("adapt:scuff").tint(GRIT), grip, Vec3.ZERO);
            k.cone(k.brush("adapt:dirt_clod", "minecraft:composter").tint(GRIT), grip, DOWN, 20.0D, 2, 0.02D, 0.06D);
        }
        k.sound("minecraft:block.ladder.step", 0.6D, 0.9D);
    }

    /** The shot breaks on the golem's guard: a ring snaps open ahead of the owner, cracked through by a star of glints, and steel sparks fly back. */
    private static void formationBlock(CueKit k) {
        Vec3 ahead = k.heading();
        Vec3 point = k.anchor().add(ahead.multiply(0.95D));
        k.point(k.brush("adapt:impact_ring", "minecraft:sweep_attack").tint(SHIELD), point, Vec3.ZERO);
        CueMotifs.star(k, k.brush("adapt:ore_glint", "minecraft:wax_off").tint(SHIELD), point, ahead, 6, 0.6D, 3);
        k.cone(k.brush("adapt:steel_spark", "minecraft:crit"), point, ahead.multiply(-1.0D), 55.0D, 6, 0.1D, 0.24D);
        k.sound("minecraft:item.shield.block", 0.6D, 0.9D);
    }

    private static void medic(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("adapt:frost_splinter", "minecraft:crit"), k.anchor(), Vec3.UP, 65.0D, 7, 0.1D, 0.24D);
            k.sound("minecraft:entity.splash_potion.break", 0.5D, 1.1D);
        }
    }

    private static void mossMend(CueKit k) {
        double height = k.number("height", 1.0D);
        if (k.at(0)) {
            k.sound("minecraft:block.moss.place", 0.5D, 1.3D);
        }
        if (k.at(9)) {
            k.cone(k.brush("adapt:leaf_fall", "minecraft:composter"), k.at(0, height * 0.8D, 0), Vec3.UP, 60.0D, 3, 0.03D, 0.08D);
        }
    }

    /** The golem slides aside: two skid marks run out under its feet and dirt sprays off the foot that pushed. */
    private static void skid(CueKit k) {
        Vec3 slide = CueKit.flat(k.vector("direction", k.heading()));
        Vec3 along = slide.lengthSquared() < 1.0E-6D ? k.heading() : slide.normalize();
        Vec3 across = CueKit.side(along).multiply(0.22D);
        Vec3 feet = k.at(0, 0.03D, 0).add(along.multiply(0.22D * k.age()));
        k.point(k.brush("adapt:scuff").tint(GRIT), feet.add(across), Vec3.ZERO);
        k.point(k.brush("adapt:scuff").tint(GRIT), feet.subtract(across), Vec3.ZERO);
        if (k.at(0)) {
            k.cone(k.brush("adapt:dirt_clod", "minecraft:composter").tint(GRIT), k.at(0, 0.1D, 0), along.multiply(-1.0D).add(0.0D, 0.5D, 0.0D), 35.0D, 4,
                    0.1D, 0.2D);
            k.sound("minecraft:entity.iron_golem.step", 0.5D, 1.6D);
        }
    }

    /** The fireball the guardian struck back sheds forge sparks behind it, with an ember now and then. */
    private static void sparkTrail(CueKit k) {
        if (k.motion().lengthSquared() < RESTING) {
            return;
        }
        Vec3 back = k.motion().multiply(-0.25D);
        int sparks = k.count(2, k.envelope(4, 0));
        for (int i = 0; i < sparks; i++) {
            k.point(k.brush("adapt:forge_spark", "minecraft:crit"), k.anchor().add(k.gauss(0.12D), k.gauss(0.12D), k.gauss(0.12D)),
                    back.add(k.gauss(0.03D), 0.02D + k.gauss(0.02D), k.gauss(0.03D)));
        }
        if (k.every(3)) {
            k.point(k.brush("adapt:ember", "minecraft:small_flame"), k.anchor(), back.multiply(0.5D));
        }
    }

    private static void stoneDraw(CueKit k) {
        if (k.every(4) && k.age() < 12) {
            k.scatter(k.brush("adapt:rock_chip", "minecraft:white_ash").tint(STONE), k.at(0, 0.1D, 0), 2, 0.8D, 0.04D);
        }
        if (k.at(0)) {
            k.sound("minecraft:block.stone.hit", 0.4D, 1.2D);
        }
        if (k.at(12)) {
            k.sound("minecraft:block.stone.place", 0.6D, 0.7D);
        }
    }

    private static void trophyGlint(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.35D, 1.9D);
        }
    }
}
