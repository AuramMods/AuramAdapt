package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/**
 * Herbalism's coded cues: growth that springs up, leaves that tumble, seeps and spores that creep. Per-crop, per-block
 * and per-step procs that fire in bulk while farming draw nothing; the changed blocks and fly-in items say it already.
 */
public final class HerbalismCues {
    private static final Rgb CRUST = Rgb.of(0xC08A4A);
    private static final Rgb LEAF = Rgb.of(0x78DC5A);

    private HerbalismCues() {
    }

    public static void register(CueSet cues) {
        cues.cue("compost_fill", 10, HerbalismCues::compostFill);
        cues.cue("bale", 10, HerbalismCues::bale);
        cues.cue("swarm_veil", 10, HerbalismCues::swarmVeil);
        cues.cue("sting", 2, HerbalismCues::sting);
        cues.cue("nylium_bloom", 14, HerbalismCues::nyliumBloom);
        cues.cue("spore_wall", 10, HerbalismCues::sporeWall);
        cues.cue("blood_absorb", 10, HerbalismCues::bloodAbsorb);
        cues.cue("pumpkin_wake", 12, HerbalismCues::pumpkinWake);
        cues.cue("forager_rush", 10, HerbalismCues::foragerRush);
        cues.cue("rain_shield", 9, HerbalismCues::rainShield);
        cues.cue("night_snack", 10, HerbalismCues::nightSnack);
        cues.cue("moss_bloom", 1, HerbalismCues::mossBloom);
        cues.cue("moss_creep", 1, (CueKit k) -> {
        });
        cues.cue("flower_lure", 10, HerbalismCues::flowerLure);
        cues.cue("scarecrow", 14, HerbalismCues::scarecrow);
        cues.cue("blood_seep", 28, HerbalismCues::bloodSeep);
        cues.cue("cascade_wave", 1, (CueKit k) -> {
        });
        cues.cue("echo_swing", 10, HerbalismCues::echoSwing);
        cues.cue("fungus_build", 22, HerbalismCues::fungusBuild);
        cues.cue("glint", 1, HerbalismCues::glint);
        cues.cue("grow", 12, HerbalismCues::grow);
        cues.cue("harvest_sweep", 16, HerbalismCues::harvestSweep);
        cues.cue("hippo_meal", 16, HerbalismCues::hippoMeal);
        cues.cue("leaf_trail", 1, (CueKit k) -> {
        });
        cues.cue("leaf_tuft", 1, (CueKit k) -> {
        });
        cues.cue("oven_puff", 12, HerbalismCues::ovenPuff);
        cues.cue("pollen_trail", 1, (CueKit k) -> {
        });
        cues.cue("replant", 6, HerbalismCues::replant);
        cues.cue("rift_harvest", 14, HerbalismCues::riftHarvest);
        cues.cue("rooted_landing", 10, HerbalismCues::rootedLanding);
        cues.cue("roots", 9, HerbalismCues::roots);
        cues.cue("shepherds_field", 1, HerbalismCues::shepherdsField);
        cues.cue("spore_cloud", 1, (CueKit k) -> {
        });
        cues.cue("spore_creep", 1, (CueKit k) -> {
        });
        cues.cue("sprout_puff", 1, (CueKit k) -> {
        });
        cues.cue("xp_fold", 1, HerbalismCues::xpFold);
        HerbalismHitCues.register(cues);
    }

    private static void grow(CueKit k) {
        if (!k.flag("mature")) {
            return;
        }
        if (k.at(0)) {
            k.sound("minecraft:item.crop.plant", 0.35D, 1.2D);
            k.sound("minecraft:block.note_block.chime", 0.3D, 1.6D);
        }
    }

    /** A replant harvest lets off a few leaves in the crop's colour. */
    private static void replant(CueKit k) {
        if (k.at(0)) {
            k.scatter(k.brush("adapt:leaf_fall").tint(cropTint(k.id("crop", null))), k.anchor(), 4, 0.25D, 0.03D);
        }
    }

    private static Rgb cropTint(Id crop) {
        if (crop == null) {
            return LEAF;
        }
        return switch (crop.path()) {
            case "wheat" -> Rgb.of(0xD8B64A);
            case "carrots" -> Rgb.of(0xE58A2A);
            case "potatoes" -> Rgb.of(0xC9A66B);
            case "beetroots" -> Rgb.of(0xA8323E);
            case "nether_wart" -> Rgb.of(0x8E1F2A);
            default -> LEAF;
        };
    }

    private static void bloodSeep(CueKit k) {
        if (k.at(0)) {
            k.scatter(k.brush("adapt:blood_drop"), k.at(0, 0.4D, 0), 4, 0.1D, 0.02D);
            k.sound("minecraft:block.honey_block.place", 0.5D, 0.6D);
        }
        if (k.at(14)) {
            k.sound("minecraft:block.mud.step", 0.4D, 0.6D);
        }
    }

    private static void echoSwing(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(3)) {
            k.cone(k.brush("adapt:leaf_fall"), k.anchor(), heading.add(0, 0.4D, 0), 40.0D, 4, 0.05D, 0.1D);
        }
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.4D, 1.8D);
        }
    }

    private static void fungusBuild(CueKit k) {
        if (k.age() < 16) {
            if (k.every(4)) {
                k.sound("minecraft:block.fungus.place", 0.6D, 0.8D);
            }
        }
        if (k.at(16)) {
            k.sound("minecraft:block.nylium.place", 0.6D, 0.6D);
        }
    }

    /** A lucky bonus is a sound only; the extra drop is there to see. */
    private static void glint(CueKit k) {
        Id sound = k.id("sound", null);
        if (sound != null && k.at(0)) {
            k.sound(sound, k.anchor(), 0.6D, 1.4D);
        }
    }

    private static void harvestSweep(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.5D, 0.8D);
        }
        if (k.at(12)) {
            k.sound("minecraft:block.sweet_berry_bush.pick_berries", 0.6D, 1.0D);
        }
    }

    private static void hippoMeal(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.pointed_dripstone.land", 1.0D, 0.25D);
            k.sound("minecraft:block.note_block.chime", 0.4D, 1.4D);
            if (k.id("glint", null) != null) {
                k.sound("minecraft:block.amethyst_block.chime", 0.5D, 1.6D);
            }
        }
    }

    /** A flame lick, a crust-brown puff rising, then oven smoke. */
    private static void ovenPuff(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("minecraft:flame"), k.anchor(), Vec3.UP, 25.0D, 4, 0.02D, 0.05D);
            k.sound("minecraft:block.furnace.fire_crackle", 0.6D, 1.2D);
        }
        if (k.during(1, 4)) {
            k.scatter(k.dust(CRUST, 1.2F), k.at(0, 0.15D * k.age(), 0), 2, 0.1D, 0.01D);
        }
        if (k.at(5)) {
            k.cone(k.brush("adapt:smoke_volume"), k.at(0, 0.6D, 0), Vec3.UP, 20.0D, 2, 0.02D, 0.04D);
            k.sound("minecraft:block.smoker.smoke", 0.5D, 1.0D);
        }
    }

    private static void riftHarvest(CueKit k) {
        if (k.at(0)) {
            k.point(k.brush("adapt:pocket_rift"), k.at(0, 0.8D, 0), Vec3.ZERO);
            k.sound("minecraft:block.portal.ambient", 0.2D, 1.8D);
        }
        if (k.at(10)) {
            k.point(k.brush("adapt:tear_edge"), k.at(0, 0.8D, 0), Vec3.ZERO);
            k.sound("minecraft:block.ender_chest.close", 0.5D, 1.2D);
        }
    }

    private static void rootedLanding(CueKit k) {
        if (!k.at(0)) {
            return;
        }
        Id dust = k.id("dust", null);
        if (dust != null) {
            k.scatter(k.brush(dust, Id.minecraft("poof")), k.at(0, 0.1D, 0), 4, 0.4D, 0.02D);
        }
        k.sound("minecraft:block.rooted_dirt.place", 0.6D, 0.7D);
    }

    private static void roots(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.hanging_roots.break", 0.6D, 0.8D);
        }
        if (k.at(2)) {
            k.sound("minecraft:block.rooted_dirt.place", 0.5D, 1.0D);
        }
    }

    /** Pets fed from the harvest: the flown meals show it, so only a bleat. */
    private static void shepherdsField(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.sheep.ambient", 0.4D, 1.2D);
        }
    }

    /** Lore charged into the book: the bottle fly-in shows it, so only the pickup chime. */
    private static void xpFold(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.experience_orb.pickup", 0.5D, 1.2D);
        }
    }

    private static void compostFill(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.composter.fill", 0.6D, 1.1D);
        }
        if (k.at(6)) {
            k.sound("minecraft:block.composter.fill_success", 0.5D, 1.2D);
        }
    }

    private static void bale(CueKit k) {
        if (k.at(6)) {
            k.scatter(k.brush("adapt:sawdust"), k.at(0, 0.8D, 0), 4, 0.15D, 0.03D);
            k.sound("minecraft:block.grass.place", 0.7D, 0.7D);
        }
        if (k.at(8)) {
            k.sound("minecraft:block.composter.fill_success", 0.6D, 1.0D);
        }
    }

    private static void swarmVeil(CueKit k) {
        if (k.age() < 9 && k.every(3)) {
            k.scatter(k.brush("adapt:shade"), k.anchor(), 1, 0.2D, 0.0D);
        }
        if (k.at(0)) {
            k.sound("minecraft:entity.bee.loop_aggressive", 0.4D, 1.2D);
        }
    }

    /** A pinch of pollen puffs off the stung wound. */
    private static void sting(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("adapt:pollen"), k.anchor(), k.heading().multiply(-1.0D), 50.0D, 3, 0.03D, 0.08D);
            k.sound("minecraft:entity.bee.sting", 0.5D, 1.2D);
        }
    }

    private static void nyliumBloom(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.fungus.place", 0.6D, 0.7D);
        }
        if (k.at(10)) {
            k.sound("minecraft:block.nylium.place", 0.5D, 0.8D);
        }
    }

    /** One line of spores lifts off the wall's base as its caps swell. */
    private static void sporeWall(CueKit k) {
        if (k.at(0)) {
            Vec3 side = CueKit.side(k.heading());
            for (int tuft = -1; tuft <= 1; tuft++) {
                k.cone(k.brush("adapt:spore"), k.anchor().add(side.multiply(1.5D * tuft)), Vec3.UP, 20.0D, 3, 0.03D, 0.06D);
            }
            k.sound("minecraft:block.fungus.place", 0.7D, 0.6D);
        }
        if (k.at(8)) {
            k.sound("minecraft:block.shroomlight.place", 0.5D, 0.8D);
        }
    }

    /** The reservoir pays for the hit: heard, not drawn round the player's own chest. */
    private static void bloodAbsorb(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.honey_bottle.drink", 0.3D, 0.7D);
        }
        if (k.at(8)) {
            k.sound("minecraft:entity.generic.drink", 0.4D, 0.8D);
        }
    }

    private static void pumpkinWake(CueKit k) {
        if (k.at(8)) {
            k.scatter(k.dust(Rgb.of(0xF08A20), 1.0F), k.at(0, 0.8D, 0), 4, 0.2D, 0.02D);
            k.sound("minecraft:block.carved_pumpkin.place", 0.7D, 1.0D);
            k.sound("minecraft:entity.snow_golem.ambient", 0.6D, 1.2D);
        }
    }

    /** The forager's rush kicks in: heard, not drawn round the player. */
    private static void foragerRush(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.azalea_leaves.break", 0.6D, 1.2D);
        }
        if (k.at(8)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.4D, 1.6D);
        }
    }

    private static void rainShield(CueKit k) {
        if (k.at(0)) {
            k.scatter(k.brush("minecraft:splash"), k.at(0, -0.9D, 0), 4, 0.4D, 0.04D);
            k.sound("minecraft:entity.player.splash", 0.4D, 1.4D);
        }
    }

    /** The night snack takes hold: heard, not drawn round the player. */
    private static void nightSnack(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.generic.eat", 0.5D, 0.8D);
        }
        if (k.at(8)) {
            k.sound("minecraft:entity.illusioner.mirror_move", 0.4D, 1.4D);
        }
    }

    private static void mossBloom(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.moss.place", 0.7D, 0.9D);
        }
    }

    /** A heart rises off the lured mob. */
    private static void flowerLure(CueKit k) {
        if (k.at(0)) {
            k.point(k.brush("minecraft:heart"), k.at(0, 0.3D, 0), new Vec3(0, 0.05D, 0));
            k.sound("minecraft:entity.bee.pollinate", 0.6D, 1.2D);
        }
    }

    private static void scarecrow(CueKit k) {
        if (k.at(0)) {
            if (k.flag("repair")) {
                k.sound("minecraft:block.grass.place", 0.8D, 1.2D);
            } else {
                k.cone(k.brush("adapt:sawdust").tint(Rgb.of(0xD8C06A)), k.at(0, 1.6D, 0), Vec3.UP, 70.0D, 12, 0.04D, 0.1D);
                k.sound("minecraft:block.grass.place", 0.8D, 0.8D);
            }
        }
        if (k.at(6) && !k.flag("repair")) {
            k.sound("minecraft:entity.parrot.imitate.phantom", 0.2D, 0.6D);
        }
    }
}
