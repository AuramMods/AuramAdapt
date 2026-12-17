package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** Kinetics pair cues, Pack Launch's landing through Water Skim. */
final class KineticsPairCuesB {
    private static final Rgb RUNE = new Rgb(176, 132, 255);
    private static final Rgb STEEL = new Rgb(214, 222, 232);
    private static final Rgb PLATE = new Rgb(176, 182, 192);

    private KineticsPairCuesB() {
    }

    static void register(CueSet cues) {
        cues.cue("pack_land", 1, KineticsPairCuesB::packLand);
        cues.cue("pack_launch", 1, KineticsPairCuesB::packLaunch);
        cues.cue("phase_lunge", 1, KineticsPairCuesB::phaseLunge);
        cues.cue("pinned_stride", 1, KineticsPairCuesB::pinnedStride);
        cues.cue("quake_shell", 1, KineticsPairCuesB::quakeShell);
        cues.cue("quiver_quake", 1, KineticsPairCuesB::quiverQuake);
        cues.cue("rune_shatter", 14, KineticsPairCuesB::runeShatter);
        cues.cue("running_edge", 1, KineticsPairCuesB::runningEdge);
        cues.cue("running_wound", 20, KineticsPairCuesB::runningWound);
        cues.cue("sandbag_brace", 1, KineticsPairCuesB::sandbagBrace);
        cues.cue("scrap_smash", 3, KineticsPairCuesB::scrapSmash);
        cues.cue("seed_land", 1, KineticsPairCuesB::seedLand);
        cues.cue("seeding_smash", 1, KineticsPairCuesB::seedingSmash);
        cues.cue("seeding_sprout", 7, KineticsPairCuesB::seedingSprout);
        cues.cue("seismic_echo", 13, KineticsPairCuesB::seismicEcho);
        cues.silent("shadow_drop");
        cues.cue("shield_comet", 1, KineticsPairCuesB::shieldComet);
        cues.cue("shield_glance", 6, KineticsPairCuesB::shieldGlance);
        cues.cue("shrapnel", 8, KineticsPairCuesB::shrapnel);
        cues.cue("small_fists", 1, KineticsPairCuesB::smallFists);
        cues.cue("spear_chisel", 1, KineticsPairCuesB::spearChisel);
        cues.cue("splitting_smash", 1, KineticsPairCuesB::splittingSmash);
        cues.cue("stepping_hop", 1, KineticsPairCuesB::steppingHop);
        cues.cue("stone_frame", 1, KineticsPairCuesB::stoneFrame);
        cues.cue("sunder_notch", 8, KineticsPairCuesB::sunderNotch);
        cues.cue("sweep_lunge", 1, KineticsPairCuesB::sweepLunge);
        cues.cue("thunder_smash", 12, KineticsPairCuesB::thunderSmash);
        cues.cue("timber_quake", 1, KineticsPairCuesB::timberQuake);
        cues.cue("time_pin", 1, KineticsPairCuesB::timePin);
        cues.cue("time_shatter", 1, KineticsPairCuesB::timeShatter);
        cues.cue("tipped_spear", 1, KineticsPairCuesB::tippedSpear);
        cues.cue("titan_hurl", 8, KineticsPairCuesB::titanHurl);
        cues.cue("wall_plant_smash", 1, KineticsPairCuesB::wallPlantSmash);
        cues.cue("wall_scuff", 1, KineticsPairCuesB::wallScuff);
        cues.cue("wall_shove", 1, KineticsPairCuesB::wallShove);
        cues.cue("water_skim", 1, KineticsPairCuesB::waterSkim);
    }

    private static void packLand(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.wolf.step", 0.6D, 0.8D);
        }
    }

    private static void packLaunch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.wolf.ambient", 0.4D, 1.4D);
        }
    }

    private static void phaseLunge(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:agility.phase_through", 0.7D, 0.9D);
        }
    }

    private static void pinnedStride(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.chain.step", 0.4D, 0.7D);
        }
    }

    private static void quakeShell(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.respawn_anchor.deplete", 0.4D, 1.4D);
        }
    }

    private static void quiverQuake(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.7D, 0.9D);
            k.sound("minecraft:entity.arrow.shoot", 0.6D, 0.6D);
        }
    }

    private static void runeShatter(CueKit k) {
        int pieces = Math.max(1, Math.min(4, k.integer("pieces", 1)));
        double half = Math.max(0.4D, k.number("height", 1.8D) * 0.5D);
        for (int piece = 0; piece < pieces; piece++) {
            Vec3 out = CueKit.turn(new Vec3(1.0D, 0.0D, 0.0D), 20.0D + piece * 137.5D);
            double lift = pieces == 1 ? 0.2D * half : half * (0.6D - 1.0D * piece / (pieces - 1));
            Vec3 spot = k.anchor().add(out.multiply(0.4D)).add(0.0D, lift, 0.0D);
            if (k.at(piece * 2)) {
                k.point(k.brush("glyph").tint(RUNE), spot, out.multiply(0.22D).add(0.0D, 0.1D, 0.0D));
                k.cone(k.brush("lapis_mote"), spot, out.add(0.0D, 0.3D, 0.0D), 30.0D, 4, 0.1D, 0.3D);
                k.sound(Id.minecraft("block.amethyst_cluster.break"), spot, 0.6D, 1.0D + 0.15D * piece);
            }
        }
    }

    private static void runningEdge(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("rune_line"), k.anchor(), heading.add(0.0D, 0.5D, 0.0D), 45.0D, 10, 0.12D, 0.25D);
            k.sound("minecraft:block.enchantment_table.use", 0.4D, 1.8D);
        }
    }

    private static void runningWound(CueKit k) {
        if (k.every(4)) {
            k.point(k.brush("blood_drop"), k.at(k.gauss(0.2D), 0.9D + k.gauss(0.3D), k.gauss(0.2D)), new Vec3(0.0D, -0.05D, 0.0D));
        }
        if (k.at(0)) {
            k.sound("minecraft:entity.player.hurt_sweet_berry_bush", 0.4D, 1.3D);
        }
    }

    private static void sandbagBrace(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.sand.place", 0.7D, 0.7D);
        }
    }

    /**
     * Scrap Smash: the struck plate pops loose in a ring on the side the blow came from, then its pieces fan out of the
     * far side, up and away from the blow.
     */
    private static void scrapSmash(CueKit k) {
        Vec3 away = k.heading();
        if (k.at(0)) {
            k.point(k.brush("impact_ring").tint(STEEL), k.anchor().subtract(away.multiply(0.4D)), Vec3.ZERO);
            k.sound("minecraft:item.armor.equip_iron", 0.6D, 0.6D);
            k.sound("minecraft:entity.item.break", 0.7D, 0.8D);
        }
        if (k.at(1)) {
            Vec3 out = away.add(0.0D, 0.45D, 0.0D);
            k.cone(k.brush("rock_chip").tint(PLATE), k.anchor(), out, 32.0D, 14, 0.25D, 0.5D);
            k.cone(k.block(Id.minecraft("iron_block")), k.anchor(), out, 35.0D, 10, 0.15D, 0.35D);
            k.cone(k.brush("steel_spark"), k.anchor(), out, 45.0D, 12, 0.3D, 0.6D);
            k.sound("minecraft:block.anvil.land", 0.3D, 1.6D);
        }
    }

    private static void seedLand(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.crop.plant", 0.5D, 1.2D);
        }
    }

    private static void seedingSmash(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.grass.break", 0.7D, 0.7D);
        }
    }

    private static void seedingSprout(CueKit k) {
        if (k.at(6)) {
            k.sound("minecraft:block.grass.place", 0.3D, 1.5D);
        }
    }

    private static void seismicEcho(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.6D, 0.6D);
        }
        if (k.every(4) && k.age() <= 12) {
            k.sound("minecraft:block.sculk_sensor.clicking", 0.3D, 0.6D + 0.1D * k.age());
        }
    }

    private static void shieldComet(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.3D, 0.0D), heading, 30.0D, 16, 0.25D, 0.5D);
            k.sound("minecraft:item.shield.block", 0.9D, 0.6D);
            k.sound("adapt:kinetics.anvil_thud", 0.7D, 0.8D);
        }
    }

    private static void shieldGlance(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("steel_spark"), k.anchor(), k.motion().lengthSquared() > 1.0E-6D ? k.motion().multiply(-1.0D) : Vec3.UP, 50.0D, 8,
                    0.15D, 0.3D);
            k.sound("minecraft:item.shield.block", 0.6D, 1.6D);
        }
    }

    private static void shrapnel(CueKit k) {
        Vec3 given = k.vector("direction", k.heading());
        Vec3 aim = given.lengthSquared() > 1.0E-6D ? given.normalize() : k.heading();
        Vec3 mouth = k.anchor().add(aim.multiply(0.6D));
        if (k.at(0)) {
            k.cone(CueMotifs.ground(k, "block", "rock_chip"), mouth, aim, 18.0D, 12, 0.3D, 0.7D);
            k.sound("minecraft:block.stone.break", 0.7D, 1.2D);
            k.sound("minecraft:entity.snowball.throw", 0.5D, 0.6D);
        }
    }

    private static void smallFists(CueKit k) {
    }

    private static void spearChisel(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("rock_chip"), k.anchor(), Vec3.UP, 60.0D, 5, 0.08D, 0.18D);
            k.sound("minecraft:block.stone.hit", 0.7D, 1.4D);
            k.sound("minecraft:item.trident.hit", 0.4D, 1.6D);
        }
    }

    private static void splittingSmash(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.7D, 0.8D);
            k.sound("minecraft:block.deepslate.break", 0.6D, 0.7D);
        }
    }

    private static void steppingHop(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:architect.foundation_place", 0.4D, 1.4D);
        }
    }

    private static void stoneFrame(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.stone.place", 0.6D, 0.8D);
        }
    }

    private static void sunderNotch(CueKit k) {
        Vec3 thrust = k.heading();
        Vec3 point = k.anchor().subtract(thrust.multiply(0.4D)).add(0.0D, -0.2D, 0.0D);
        if (k.at(0)) {
            k.sound("minecraft:item.axe.scrape", 0.6D, 1.2D);
        }
        if (k.at(1)) {
            k.cone(k.brush("rock_chip").tint(PLATE), point, thrust.multiply(-0.5D).add(0.0D, 0.2D, 0.0D), 40.0D, 6, 0.1D, 0.25D);
        }
        if (k.at(2)) {
            k.cone(k.brush("steel_spark"), point, thrust.multiply(-0.4D).add(0.0D, -1.0D, 0.0D), 30.0D, 8, 0.1D, 0.3D);
            k.sound("minecraft:block.anvil.place", 0.3D, 1.6D);
        }
    }

    private static void sweepLunge(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.7D, 1.0D);
        }
    }

    private static void thunderSmash(CueKit k) {
        Vec3 ground = k.at(0.0D, 0.08D, 0.0D);
        if (k.at(0)) {
            k.sound("minecraft:entity.lightning_bolt.thunder", 0.5D, 1.4D);
        }
        if (k.at(2)) {
            k.cone(k.brush("gust"), ground, Vec3.UP, 35.0D, 5, 0.03D, 0.08D);
            k.sound("minecraft:block.fire.extinguish", 0.3D, 1.4D);
        }
    }

    private static void timberQuake(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.wood.break", 0.8D, 0.6D);
            k.sound("adapt:kinetics.anvil_thud", 0.5D, 0.9D);
        }
    }

    private static void timePin(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.bell.resonate", 0.4D, 1.8D);
        }
    }

    private static void timeShatter(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.glass.break", 0.7D, 1.4D);
            k.sound("minecraft:block.bell.use", 0.4D, 1.6D);
        }
    }

    private static void tippedSpear(CueKit k) {
        Rgb tint = k.color("tint", new Rgb(150, 100, 220));
        if (k.at(0)) {
            k.cone(k.dust(tint, 1.3F), k.anchor(), k.heading(), 50.0D, 14, 0.12D, 0.3D);
            k.sound("minecraft:entity.splash_potion.break", 0.5D, 1.4D);
        }
    }

    private static void titanHurl(CueKit k) {
        if (k.during(0, 8)) {
            k.point(k.brush("gust"), k.at(0.0D, 0.6D, 0.0D), k.motion().multiply(-0.2D));
        }
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.knockback", 0.8D, 0.6D);
            k.sound("minecraft:entity.iron_golem.attack", 0.4D, 0.8D);
        }
    }

    private static void wallPlantSmash(CueKit k) {
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.6D, 0.0D), Vec3.UP, 40.0D, 8, 0.1D, 0.25D);
            k.sound("adapt:agility.wall_kick", 0.7D, 0.8D);
        }
    }

    private static void wallScuff(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.stone.hit", 0.6D, 0.8D);
        }
    }

    private static void wallShove(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.7D, 1.0D);
            k.sound("minecraft:block.stone.break", 0.5D, 0.7D);
        }
    }

    private static void waterSkim(CueKit k) {
    }
}
