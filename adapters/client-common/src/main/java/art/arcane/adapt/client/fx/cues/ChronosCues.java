package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Vec3;

/** Chronos's coded cues. */
public final class ChronosCues {
    private ChronosCues() {
    }

    public static void register(CueSet cues) {
        ChronosHitCues.register(cues);
        ChronosFieldCues.register(cues);
        cues.silent("fast_hours_bank");
        cues.cue("accel", 1, ChronosCues::accel);
        cues.cue("growth", 1, ChronosCues::growth);
        cues.cue("bottle_empty", 4, ChronosCues::bottleEmpty);
        cues.cue("bottle_full", 1, ChronosCues::bottleFull);
        cues.cue("sand_pour", 4, ChronosCues::sandPour);
        cues.cue("root", 20, ChronosCues::root);
        cues.cue("freeze", 1, ChronosCues::freeze);
        cues.cue("debt", 1, ChronosCues::debt);
        cues.cue("overtime", 1, ChronosCues::overtime);
        cues.cue("overtime_stretch", 1, ChronosCues::overtimeStretch);
        cues.cue("hourglass", 6, ChronosCues::hourglass);
        cues.cue("slowfall", 1, ChronosCues::slowfall);
        cues.cue("pocket_drift", 1, ChronosCues::pocketDrift);
        cues.cue("restore", 2, ChronosCues::restore);
        cues.cue("long_undo", 1, ChronosCues::longUndo);
        cues.cue("long_undo_block", 1, ChronosCues::longUndoBlock);
        cues.cue("overclock", 1, ChronosCues::overclock);
        cues.cue("paused_potions", 1, ChronosCues::pausedPotions);
        cues.cue("season_turn", 1, ChronosCues::seasonTurn);
        ChronosAdaptRewindCues.register(cues);
        ChronosPairCues.register(cues);
    }

    private static void accel(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.note_block.hat", 0.4D, 1.5D);
        }
    }

    private static void growth(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.4D, 1.5D);
        }
    }

    /** The bottle runs dry: a low note, then a dead tick. */
    private static void bottleEmpty(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.note_block.bass", 0.35D, 0.7D);
        }
        if (k.at(3)) {
            k.sound("minecraft:block.note_block.hat", 0.35D, 0.6D);
        }
    }

    /** The bottle fills: one high chime; the bottle's fill model shows the rest. */
    private static void bottleFull(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.35D, 1.9D);
    }

    /** A short pour of sand from about a block up. */
    private static void sandPour(CueKit k) {
        if (k.at(0)) {
            ChronosArt.sandFall(k, k.anchor().add(0.0D, 1.1D, 0.0D), 5, 0.06D);
            k.sound("minecraft:block.sand.place", 0.4D, 1.4D);
        }
    }

    private static void root(CueKit k) {
        if (k.at(1)) {
            k.sound("minecraft:item.lodestone_compass.lock", 0.6D, 0.8D);
        }
    }

    private static void freeze(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.glass.place", 0.5D, 1.5D);
        }
    }

    /** Borrowed Time's debt moving: a sand step; the HUD hourglass shows what is owed. */
    private static void debt(CueKit k) {
        k.sound("minecraft:block.sand.step", 0.3D, 1.0D);
    }

    private static void overtime(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.3D, 0.8D);
        }
    }

    /** A stretched effect: a chime; the effect icon's ring shows the extra time. */
    private static void overtimeStretch(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.35D, 1.6D);
    }

    private static void hourglass(CueKit k) {
        if (k.flag("flip")) {
            return;
        }
        if (k.at(0)) {
            k.sound("minecraft:block.bell.use", 0.6D, 0.5D);
        }
    }

    private static void slowfall(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.3D, 0.8D);
    }

    /** A Pocket Watch drift pulse: the chime the server asks for, nothing drawn. */
    private static void pocketDrift(CueKit k) {
        double volume = k.number("volume", 0.0D);
        if (volume > 0.0D) {
            k.sound("minecraft:block.amethyst_block.chime", volume, k.number("pitch", 1.0D));
        }
    }

    private static void restore(CueKit k) {
        Vec3 center = k.anchor();
        if (k.at(0)) {
            k.sound("minecraft:block.anvil.use", 0.3D, 1.8D);
        }
        if (k.at(1)) {
            k.scatter(k.brush("adapt:xp_glint"), center, 3, 0.1D, 0.0D);
        }
    }

    /** Long Undo: the deep chime of time running back; each block shows its own going. */
    private static void longUndo(CueKit k) {
        k.sound("minecraft:block.amethyst_block.resonate", 0.5D, 0.6D);
    }

    /** One block of a Long Undo as the server clears it: a few of its own fragments lift off where it stood. */
    private static void longUndoBlock(CueKit k) {
        Id type = k.id("block", null);
        if (type != null) {
            k.scatter(k.block(type), k.anchor(), 4, 0.3D, 0.04D);
        }
        k.sound("minecraft:block.sand.step", 0.2D, 1.4D + k.random().nextDouble() * 0.3D);
    }

    private static void overclock(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.respawn_anchor.charge", 0.4D, 1.6D);
        }
    }

    private static void pausedPotions(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.brewing_stand.brew", 0.5D, 1.5D);
        }
    }

    /** Season Turn: a few sprouts and a chime over each batch of crops it ages. */
    private static void seasonTurn(CueKit k) {
        k.scatter(k.brush("adapt:sprout"), k.anchor().add(0.0D, 0.6D, 0.0D), 4, 0.3D, 0.02D);
        k.sound("minecraft:block.note_block.chime", 0.3D, 1.2D);
    }
}
