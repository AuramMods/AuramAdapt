package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;

/** Enchanting's skill-wide moments at the table: the enchant chime and the high-level celebration. */
final class EnchantingHitCues {
    private EnchantingHitCues() {
    }

    static void register(CueSet cues) {
        cues.cue("enchant_spark", 12, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.amethyst_block.chime", 0.4D, 1.2D);
            }
        });
        cues.cue("high_enchant", 24, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.beacon.activate", 0.6D, 1.0D);
            }
            if (k.at(10)) {
                k.scatter(k.brush("adapt:xp_glint", "minecraft:end_rod"), k.at(0.0D, 1.2D, 0.0D), 3, 0.2D, 0.03D);
                k.sound("minecraft:entity.player.levelup", 0.5D, 1.3D);
            }
        });
    }
}
