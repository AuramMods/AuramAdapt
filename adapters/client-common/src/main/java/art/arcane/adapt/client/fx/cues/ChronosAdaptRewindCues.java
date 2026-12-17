package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** Chronos's cues for going back: rewinds, recalls, echoes and afterimages along a path. */
final class ChronosAdaptRewindCues {
    private static final Rgb ASH = Rgb.of(0x6E6455);
    private static final Rgb TRACE = Rgb.of(0xE2C478);

    private ChronosAdaptRewindCues() {
    }

    static void register(CueSet cues) {
        cues.cue("rewind", 1, ChronosAdaptRewindCues::rewind);
        cues.cue("rewind_arrive", 3, ChronosAdaptRewindCues::rewindArrive);
        cues.cue("rewind_fizzle", 1, ChronosAdaptRewindCues::rewindFizzle);
        cues.cue("rewind_mark", 1, ChronosAdaptRewindCues::rewindMark);
        cues.cue("rewind_trace", 1, ChronosAdaptRewindCues::rewindTrace);
        cues.cue("recall", 1, ChronosAdaptRewindCues::recall);
        cues.cue("recall_blink", 100, ChronosAdaptRewindCues::recallBlink);
        cues.cue("rewound_companion", 1, ChronosAdaptRewindCues::rewoundCompanion);
        cues.cue("echo", 1, ChronosAdaptRewindCues::echo);
        cues.cue("echo_trail", 4, ChronosAdaptRewindCues::echoTrail);
        cues.cue("echo_strike", 3, ChronosAdaptRewindCues::echoStrike);
        cues.cue("dejavu", 1, ChronosAdaptRewindCues::dejavu);
    }

    private static void rewind(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 0.6D);
        }
    }

    private static void rewindArrive(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.resonate", 0.5D, 0.9D);
        }
        if (k.firstPersonActor()) {
            return;
        }
    }

    /** A rewind with nothing to go back to: a little ash falls and a dull tick. */
    private static void rewindFizzle(CueKit k) {
        Vec3 center = k.anchor();
        CueKit.Brush ash = k.dust(ASH, 0.8F);
        int total = k.count(3);
        for (int mote = 0; mote < total; mote++) {
            k.point(ash, center.add(k.gauss(0.15D), k.gauss(0.15D), k.gauss(0.15D)), new Vec3(0.0D, -0.02D, 0.0D));
        }
        k.sound("minecraft:block.note_block.hat", 0.35D, 0.6D);
    }

    /**
     * One step of the modded Rewind running back along its way: small sand-coloured motes left where the player passed.
     * The rewinding player sees only the one at the feet, out of the camera.
     */
    private static void rewindTrace(CueKit k) {
        if (!k.at(0)) {
            return;
        }
        CueKit.Brush mote = k.dust(TRACE, 0.7F);
        Vec3 drift = new Vec3(0.0D, 0.004D, 0.0D);
        k.point(mote, k.anchor().add(0.0D, 0.1D, 0.0D), drift);
        if (!k.firstPersonActor()) {
            k.point(mote, k.anchor().add(0.0D, 0.9D, 0.0D), drift);
        }
    }

    private static void rewindMark(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.lodestone_compass.lock", 0.5D, 1.6D);
        }
    }

    private static void recall(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 0.5D);
        }
    }

    private static void recallBlink(CueKit k) {
        int window = (int) Math.max(10.0D, Math.min(k.lifetime(), k.number("ticks", 60.0D)));
        if (k.age() >= window) {
            return;
        }
        if (k.at(0)) {
            k.sound("minecraft:entity.illusioner.mirror_move", 0.3D, 1.4D);
        }
    }

    private static void rewoundCompanion(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.illusioner.mirror_move", 0.4D, 1.2D);
        }
    }

    private static void echo(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 1.35D);
        }
    }

    /** The echo projectile's wake: a sparse afterimage left behind it. */
    private static void echoTrail(CueKit k) {
        if (k.every(3)) {
            k.point(ChronosArt.sprite(k, ChronosArt.GHOST), k.anchor(), k.motion().multiply(-0.15D));
        }
    }

    private static void echoStrike(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.5D, 0.6D);
        }
        if (k.at(2)) {
            k.sound("minecraft:block.amethyst_block.resonate", 0.5D, 1.4D);
        }
    }

    private static void dejavu(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.illusioner.mirror_move", 0.3D, 1.2D);
        }
    }
}
