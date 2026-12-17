package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.api.fx.FxArgs;
import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

import java.util.function.Consumer;

/** Discovery's coded cues: short ink, glint and stamp marks for fired abilities, and sounds where a mark adds nothing. */
public final class DiscoveryCues {
    private static final Rgb PIN_RED = Rgb.of(0xC0392B);

    private DiscoveryCues() {
    }

    public static void register(CueSet cues) {
        cues.cue("novel_craft", 1, (CueKit k) -> sound(k, "minecraft:ui.cartography_table.take_result", 0.5D, 1.4D));
        cues.cue("bark_chips", 1, (CueKit k) -> sound(k, "minecraft:item.axe.strip", 0.6D, 0.9D));
        cues.cue("potion_pawn", 1, (CueKit k) -> sound(k, "minecraft:entity.generic.drink", 0.5D, 1.2D));
        cues.cue("remedy", 1, (CueKit k) -> sound(k, "minecraft:item.bottle.fill", 0.6D, 1.2D));
        cues.cue("bark_shield", 1, (CueKit k) -> sound(k, "minecraft:block.wood.break", 0.8D, 0.8D));
        cues.cue("bottle_pour", 1, (CueKit k) -> sound(k, "minecraft:block.amethyst_block.resonate", 0.4D, 1.4D));
        cues.cue("fold_out", 1, (CueKit k) -> sound(k, "minecraft:item.book.page_turn", 0.7D, 0.8D));
        cues.cue("mend_glint", 1, (CueKit k) -> sound(k, "minecraft:block.smithing_table.use", 0.35D, 1.6D));
        cues.cue("waypoint", 1, (CueKit k) -> sound(k, "minecraft:item.lodestone_compass.lock", 0.6D, 1.4D));
        cues.cue("sense_pulse", 1, (CueKit k) -> sound(k, "minecraft:block.amethyst_block.chime", 0.22D, 1.9D));
        cues.cue("trade_pact", 1, (CueKit k) -> sound(k, "minecraft:entity.villager.celebrate", 0.8D, 1.0D));
        cues.cue("rubble_pay", 1, (CueKit k) -> sound(k, "minecraft:block.gravel.break", 0.8D, 0.8D));
        cues.cue("map_fizzle", 1, DiscoveryCues::mapFizzle);
        cues.cue("salvage", 2, DiscoveryCues::salvage);
        cues.cue("appraise", 12, DiscoveryCues::appraise);
        cues.cue("brushed_find", 2, DiscoveryCues::brushedFind);
        cues.cue("brush_stroke", 10, DiscoveryCues::brushStroke);
        cues.silent("drawn_line");
        cues.cue("ground_ripple", 1, DiscoveryCues::groundRipple);
        cues.cue("ink_line", 40, DiscoveryCues::inkLine);
        cues.cue("ink_splash", 10, DiscoveryCues::inkSplash);
        cues.cue("page_flutter", 1, DiscoveryCues::pageFlutter);
        cues.cue("lorekeeper", 12, DiscoveryCues::lorekeeper);
        cues.cue("map_pin", 200, DiscoveryCues::mapPin);
        cues.cue("parry", 8, DiscoveryCues::parry);
        cues.cue("xp_shield", 14, DiscoveryCues::xpShield);
        cues.cue("xp_clutch", 1, DiscoveryCues::xpClutch);
        cues.cue("unity_milestone", 1, DiscoveryCues::unityMilestone);
        cues.cue("study_strike", 1, DiscoveryCues::studyStrike);
        cues.cue("discovery_find", 1, DiscoveryCues::discoveryFind);
        cues.cue("banner", 18, (CueKit k) -> hud(k, DiscoveryHud::banner, "minecraft:ui.cartography_table.take_result"));
        cues.cue("field_notes", 14, (CueKit k) -> hud(k, DiscoveryHud::notes, "minecraft:item.book.page_turn"));
        cues.cue("compass", 1, (CueKit k) -> hud(k, DiscoveryHud::compass, null));
    }

    /** Hands a HUD cue meant for this client's player to its panel on the first tick, with its sound. */
    private static void hud(CueKit k, Consumer<FxArgs> panel, String sound) {
        if (k.at(0) && DiscoveryHud.forMe(k.args())) {
            panel.accept(k.args());
            if (sound != null) {
                k.sound(sound, 0.5D, 1.2D);
            }
        }
    }

    /** The ability's sound alone, once. */
    private static void sound(CueKit k, String sound, double volume, double pitch) {
        if (k.at(0)) {
            k.sound(sound, volume, pitch);
        }
    }

    /** The refusal sound the server names, with no mark. */
    private static void mapFizzle(CueKit k) {
        if (k.at(0)) {
            k.sound(k.id("sound", Id.minecraft("block.note_block.bass")), k.anchor(), 0.5D, k.number("pitch", 0.6D));
        }
    }

    /** A small burst of forge sparks as the gear breaks down. */
    private static void salvage(CueKit k) {
        if (k.at(0)) {
            k.sphere(k.brush("adapt:forge_spark"), k.anchor(), 0.15D, 8, 0.15D, false);
            k.sound("minecraft:entity.item.break", 0.6D, 0.9D);
        }
    }

    private static void appraise(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.book.page_turn", 0.6D, 1.3D);
        }
        if (k.at(4)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.6D, 1.5D);
        }
    }

    /** One glint pops over the block as the extra find comes out. */
    private static void brushedFind(CueKit k) {
        if (k.at(0)) {
            k.sphere(k.brush("adapt:xp_glint"), k.at(0, 0.6D, 0), 0.15D, 8, 0.1D, false);
            k.sound("minecraft:block.amethyst_block.chime", 0.6D, 1.3D);
        }
    }

    private static void brushStroke(CueKit k) {
        int stage = Math.max(1, k.integer("stage", 1));
        if (k.at(0)) {
            k.sound("minecraft:item.brush.brushing.sand", 0.5D, 0.9D + 0.12D * stage);
        }
    }

    private static void groundRipple(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.sculk.spread", 0.5D, 1.2D);
        }
    }

    /** A thin ink contrail behind the leaping player. */
    private static void inkLine(CueKit k) {
        if (k.every(2)) {
            k.point(k.brush("adapt:thread"), k.at(0, 0.2D, 0), k.motion().multiply(-0.3D));
        }
    }

    private static void inkSplash(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("adapt:ink"), k.at(0, 0.2D, 0), Vec3.UP, 55.0D, 6, 0.12D, 0.25D);
            k.sound("minecraft:item.ink_sac.use", 0.7D, 0.9D);
        }
    }

    private static void pageFlutter(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:ui.cartography_table.take_result", 0.5D, 0.9D);
        }
    }

    private static void lorekeeper(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.book.page_turn", 0.6D, 1.0D);
        }
        if (k.at(6)) {
            k.sound("minecraft:block.enchantment_table.use", 0.7D, 1.3D);
        }
    }

    private static void mapPin(CueKit k) {
        if (!DiscoveryHud.forMe(k.args())) {
            return;
        }
        if (k.every(4)) {
            k.point(k.brush("adapt:clock_tick").tint(PIN_RED), k.at(0, 1.7D, 0), Vec3.ZERO);
        }
        if (k.at(0)) {
            k.sound("minecraft:item.lodestone_compass.lock", 0.6D, 1.2D);
        }
    }

    private static void parry(CueKit k) {
        Vec3 look = k.heading();
        if (k.at(2)) {
            k.cone(k.brush("adapt:steel_spark"), k.at(0, 1.2D, 0).add(look.multiply(0.8D)), look, 40.0D, 8, 0.1D, 0.25D);
            k.sound("minecraft:block.note_block.hat", 0.6D, 1.8D);
        }
        if (k.at(0)) {
            k.sound("minecraft:item.shield.block", 0.7D, 1.3D);
        }
    }

    private static void xpShield(CueKit k) {
        if (k.color("tint", null) != null) {
            sound(k, "minecraft:item.bottle.empty", 0.6D, 0.8D);
            return;
        }
        if (k.at(0)) {
            k.sound("adapt:discovery.xp_shield", 0.7D, 1.2D);
        }
        if (k.at(5)) {
            k.sound("minecraft:block.glass.break", 0.3D, 1.6D);
        }
    }

    private static void xpClutch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:ui.toast.challenge_complete", 0.5D, 1.0D);
        }
    }

    private static void unityMilestone(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:ui.toast.challenge_complete", 0.3D, 1.0D);
        }
    }

    /** The studied insight bursts out through the target on the finishing blow. */
    private static void studyStrike(CueKit k) {
        if (k.at(0)) {
            Vec3 heading = k.heading();
            k.cone(k.brush("adapt:glyph", "minecraft:enchant"), k.anchor(), heading, 25.0D, k.count(6), 0.2D, 0.45D);
            k.cone(k.brush("adapt:xp_glint", "minecraft:crit"), k.anchor(), heading, 12.0D, k.count(4), 0.3D, 0.6D);
            k.sound("minecraft:entity.player.attack.crit", 0.7D, 1.3D);
        }
    }

    static void discoveryFind(CueKit k) {
        if (k.flag("rare")) {
            sound(k, "minecraft:block.amethyst_block.chime", 0.6D, 1.5D);
        }
    }
}
