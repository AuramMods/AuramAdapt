package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Vec3;

/** Agility pair cues, Pick Brake's groove through Well-Fed Stride. */
final class AgilityPairCuesB {
    private AgilityPairCuesB() {
    }

    static void register(CueSet cues) {
        cues.cue("pick_groove", 14, AgilityPairCuesB::pickGroove);
        cues.cue("pocket_handhold", 4, AgilityPairCuesB::pocketHandhold);
        cues.cue("quarry_land", 1, AgilityPairCuesB::quarryLand);
        cues.cue("quarry_legs", 1, AgilityPairCuesB::quarryLegs);
        cues.cue("quarry_mark", 1, AgilityPairCuesB::quarryMark);
        cues.cue("reach_arc", 1, AgilityPairCuesB::reachArc);
        cues.cue("return_fire", 4, AgilityPairCuesB::returnFire);
        cues.cue("rising_hew", 7, AgilityPairCuesB::risingHew);
        cues.cue("run_it_down", 1, AgilityPairCuesB::runItDown);
        cues.cue("rune_etch", 16, AgilityPairCuesB::runeEtch);
        cues.cue("runners_ration", 1, AgilityPairCuesB::runnersRation);
        cues.cue("running_dose", 1, AgilityPairCuesB::runningDose);
        cues.cue("running_pack", 1, AgilityPairCuesB::runningPack);
        cues.cue("saddle_drop", 8, AgilityPairCuesB::saddleDrop);
        cues.cue("sand_swim", 1, AgilityPairCuesB::sandSwim);
        cues.cue("scaffold_top", 1, AgilityPairCuesB::scaffoldTop);
        cues.cue("shadow_dash", 1, AgilityPairCuesB::shadowDash);
        cues.cue("shed_plating", 5, AgilityPairCuesB::shedPlating);
        cues.cue("shield_deflect", 1, AgilityPairCuesB::shieldDeflect);
        cues.cue("shield_roll", 1, AgilityPairCuesB::shieldRoll);
        cues.cue("sideways_smash", 1, AgilityPairCuesB::sidewaysSmash);
        cues.cue("skipping_stone", 9, AgilityPairCuesB::skippingStone);
        cues.silent("slick_slide");
        cues.cue("slide_tackle", 1, AgilityPairCuesB::slideTackle);
        cues.cue("sliding_draw", 1, AgilityPairCuesB::slidingDraw);
        cues.cue("sliding_tackle", 1, AgilityPairCuesB::slidingTackle);
        cues.cue("slipstream_pocket", 7, AgilityPairCuesB::slipstreamPocket);
        cues.cue("splitting_dash", 2, AgilityPairCuesB::splittingDash);
        cues.cue("springback_riposte", 1, AgilityPairCuesB::springbackRiposte);
        cues.cue("springback_rise", 1, AgilityPairCuesB::springbackRise);
        cues.silent("stasis_clock");
        cues.cue("stone_stride", 1, AgilityPairCuesB::stoneStride);
        cues.cue("studied_roll", 16, AgilityPairCuesB::studiedRoll);
        cues.cue("tailored_stride", 1, AgilityPairCuesB::tailoredStride);
        cues.cue("tuck_and_vanish", 10, AgilityPairCuesB::tuckAndVanish);
        cues.cue("wall_kick_off", 1, AgilityPairCuesB::wallKickOff);
        cues.cue("wall_spring_cut", 1, AgilityPairCuesB::wallSpringCut);
        cues.cue("wall_stasis", 1, AgilityPairCuesB::wallStasis);
        cues.cue("warded_reflexes", 1, AgilityPairCuesB::wardedReflexes);
        cues.cue("waterfall_latch", 1, AgilityPairCuesB::waterfallLatch);
        cues.cue("well_fed_stride", 1, AgilityPairCuesB::wellFedStride);
    }

    private static void pickGroove(CueKit k) {
        double pitch = k.number("pitch", 1.0D);
        if (k.at(0)) {
            k.sound("minecraft:block.grindstone.use", 0.4D, pitch);
        }
    }

    private static void pocketHandhold(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.stone.place", 0.5D, 1.4D);
        }
        if (k.at(3)) {
            k.sound("minecraft:item.armor.equip_leather", 0.4D, 1.2D);
        }
    }

    private static void quarryLand(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.gravel.fall", 0.5D, 0.9D);
        }
    }

    private static void quarryLegs(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.stone.step", 0.6D, 0.8D);
        }
    }

    private static void quarryMark(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.experience_orb.pickup", 0.4D, 0.6D);
        }
    }

    private static void reachArc(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.3D, 1.9D);
        }
    }

    private static void returnFire(CueKit k) {
        Vec3 motion = k.motion();
        k.point(k.brush("living_arrow_trail"), k.anchor(), motion.multiply(-0.1D));
    }

    private static void risingHew(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.7D, 0.8D);
        }
        if (k.at(2) && k.flag("split")) {
            k.cone(k.brush("woodchip"), k.at(0.0D, 1.0D, 0.0D), heading.multiply(-1.0D).add(0.0D, 0.5D, 0.0D), 50.0D, 14, 0.15D, 0.35D);
            k.sound("minecraft:item.shield.break", 0.8D, 1.0D);
            k.sound("minecraft:block.wood.break", 0.6D, 0.8D);
        }
    }

    private static void runItDown(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.wolf.growl", 0.35D, 1.4D);
        }
    }

    private static void runeEtch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.enchantment_table.use", 0.5D, 1.4D);
        }
        if (k.at(12)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.6D, 1.2D);
        }
    }

    private static void runnersRation(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.generic.eat", 0.4D, 1.3D);
        }
    }

    private static void runningDose(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.generic.drink", 0.4D, 1.3D);
        }
    }

    private static void runningPack(CueKit k) {
    }

    private static void saddleDrop(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.horse.saddle", 0.7D, 1.0D);
            k.sound("minecraft:entity.horse.angry", 0.4D, 1.2D);
        }
        if (k.at(4)) {
            k.sound("minecraft:entity.horse.gallop", 0.6D, 1.0D);
        }
    }

    private static void sandSwim(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.sand.break", 0.5D, 0.9D);
        }
    }

    private static void scaffoldTop(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.scaffolding.place", 0.7D, 1.0D);
            k.sound("minecraft:block.bamboo.place", 0.4D, 1.4D);
        }
    }

    private static void shadowDash(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.phantom.flap", 0.4D, 0.7D);
        }
    }

    private static void shedPlating(CueKit k) {
        Vec3 chest = k.at(0.0D, 1.1D, 0.0D);
        if (k.at(0)) {
            for (int i = 0; i < 6; i++) {
                Vec3 out = CueKit.turn(new Vec3(1.0D, 0.0D, 0.0D), i * 60.0D + k.random().nextDouble() * 20.0D);
                k.point(k.brush("steel_spark"), chest.add(out.multiply(0.35D)), out.multiply(0.25D).add(0.0D, 0.15D, 0.0D));
                k.point(k.brush("afterimage"), chest.add(out.multiply(0.35D)), out.multiply(0.1D));
            }
            k.sound("minecraft:entity.item.break", 0.6D, 1.2D);
        }
        if (k.at(4)) {
            k.sound("minecraft:item.armor.equip_chain", 0.5D, 1.4D);
        }
    }

    private static void shieldDeflect(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.shield.block", 0.7D, 1.4D);
        }
    }

    private static void shieldRoll(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.shield.block", 0.4D, 1.6D);
        }
    }

    private static void sidewaysSmash(CueKit k) {
        Vec3 heading = k.heading();
        Vec3 side = CueKit.side(heading);
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.3D, 0.0D), side, 25.0D, 10, 0.25D, 0.45D);
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.3D, 0.0D), side.multiply(-1.0D), 25.0D, 10, 0.25D, 0.45D);
            k.sound("minecraft:entity.player.attack.knockback", 0.8D, 0.7D);
            k.sound("adapt:kinetics.anvil_thud", 0.4D, 1.2D);
        }
    }

    private static void skippingStone(CueKit k) {
        if (k.at(0)) {
            k.point(k.brush("minecraft:splash"), k.at(0.0D, 0.2D, 0.0D), Vec3.ZERO);
            k.sound("minecraft:entity.player.splash", 0.4D, 1.6D);
        }
    }

    private static void slideTackle(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.2D, 0.0D), heading, 30.0D, 12, 0.2D, 0.4D);
            k.sound("minecraft:item.shield.block", 0.8D, 0.8D);
            k.sound("minecraft:entity.player.attack.knockback", 0.7D, 0.9D);
        }
    }

    private static void slidingDraw(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.arrow.shoot", 0.5D, 1.4D);
        }
    }

    private static void slidingTackle(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.knockback", 0.6D, 0.8D);
        }
    }

    private static void slipstreamPocket(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.ender_chest.open", 0.35D, 1.6D);
        }
        if (k.at(6)) {
            k.sound("minecraft:block.ender_chest.close", 0.3D, 1.8D);
        }
    }

    private static void splittingDash(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(1)) {
            k.cone(k.brush("woodchip"), k.at(0.0D, 1.0D, 0.0D), heading, 40.0D, 8, 0.12D, 0.25D);
            k.sound("minecraft:item.axe.strip", 0.6D, 1.2D);
        }
    }

    private static void springbackRiposte(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.crit", 0.7D, 1.4D);
        }
    }

    private static void springbackRise(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.breeze.jump", 0.5D, 1.5D);
        }
    }

    private static void stoneStride(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.stone.place", 0.5D, 1.2D);
        }
    }

    private static void studiedRoll(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.enchantment_table.use", 0.4D, 1.6D);
        }
        if (k.at(9)) {
            k.sound("minecraft:entity.experience_orb.pickup", 0.5D, 1.2D);
        }
    }

    private static void tailoredStride(CueKit k) {
        k.sound("minecraft:item.armor.equip_iron", 0.25D, 1.2D);
    }

    private static void tuckAndVanish(CueKit k) {
        if (k.at(0)) {
            k.scatter(k.brush("smoke_volume"), k.at(0.0D, 0.5D, 0.0D), 5, 0.4D, 0.02D);
            k.sound("minecraft:entity.illusioner.mirror_move", 0.5D, 1.3D);
        }
    }

    private static void wallKickOff(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.strong", 0.8D, 1.1D);
        }
    }

    private static void wallSpringCut(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.8D, 1.3D);
        }
    }

    private static void wallStasis(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.bell.resonate", 0.4D, 1.6D);
            k.sound("minecraft:block.note_block.hat", 0.5D, 0.6D);
        }
    }

    private static void wardedReflexes(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 1.6D);
        }
    }

    private static void waterfallLatch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.splash", 0.4D, 1.4D);
        }
    }

    private static void wellFedStride(CueKit k) {
        if (k.at(0)) {
            k.sound(Id.minecraft("entity.player.burp"), k.anchor(), 0.2D, 1.4D);
        }
    }
}
