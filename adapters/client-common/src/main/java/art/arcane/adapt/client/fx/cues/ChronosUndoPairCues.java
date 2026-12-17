package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Vec3;

/** Chronos pair cues that run something backward: replayed paths, recalled mobs and gear put back the way it was. */
final class ChronosUndoPairCues {
    private ChronosUndoPairCues() {
    }

    static void register(CueSet cues) {
        cues.cue("back_to_the_wound", 5, ChronosUndoPairCues::backToTheWound);
        cues.cue("echoed_deaths", 1, ChronosUndoPairCues::echoedDeaths);
        cues.cue("mended_moment", 1, ChronosUndoPairCues::mendedMoment);
        cues.cue("recall_grip", 4, ChronosUndoPairCues::recallGrip);
        cues.cue("recall_roster", 1, ChronosUndoPairCues::recallRoster);
        cues.cue("rewound_stride", 1, ChronosUndoPairCues::rewoundStride);
        cues.cue("rewound_throw", 1, ChronosUndoPairCues::rewoundThrow);
        cues.cue("second_look", 1, ChronosUndoPairCues::secondLook);
        cues.cue("unworn_gear", 1, ChronosUndoPairCues::unwornGear);
        cues.cue("unworn_shield", 1, ChronosUndoPairCues::unwornShield);
    }

    private static void backToTheWound(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 0.5D);
        }
        if (k.at(4)) {
            k.sound("minecraft:block.amethyst_block.resonate", 0.6D, 0.8D);
        }
    }

    private static void echoedDeaths(CueKit k) {
        k.sound("minecraft:entity.generic.explode", 0.45D, 1.6D);
    }

    /** Mended Moment: the repair's sound; the shimmer layer shows it. */
    private static void mendedMoment(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.4D, 0.9D);
        k.sound("minecraft:block.anvil.use", 0.3D, 1.6D);
    }

    private static void recallGrip(CueKit k) {
        Vec3 path = ChronosArt.path(k);
        Vec3 end = k.anchor().add(path);
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 0.6D);
        }
        if (k.at(3)) {
            k.scatter(k.brush(ChronosArt.SAND), end, 6, 0.2D, 0.03D);
        }
    }

    private static void recallRoster(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.iron_golem.repair", 0.5D, 1.4D);
        }
    }

    private static void rewoundStride(CueKit k) {
        k.sound("minecraft:entity.breeze.slide", 0.5D, 1.3D);
    }

    /** Rewound Throw: the axe's return sound; it flies back as an item. */
    private static void rewoundThrow(CueKit k) {
        k.sound("minecraft:item.trident.return", 0.6D, 1.3D);
    }

    private static void secondLook(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.5D, 1.4D);
    }

    /** Unworn Gear: the restore sound; the piece flies back as an item. */
    private static void unwornGear(CueKit k) {
        k.sound("minecraft:block.smithing_table.use", 0.4D, 1.4D);
    }

    /** Unworn Shield: a chime as the shield's wear is put back. */
    private static void unwornShield(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.4D, 1.4D);
    }
}
