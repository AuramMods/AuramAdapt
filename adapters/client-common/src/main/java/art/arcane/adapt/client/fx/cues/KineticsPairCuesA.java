package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** Kinetics pair cues, Air Catch through Pack Brace. */
final class KineticsPairCuesA {
    private KineticsPairCuesA() {
    }

    static void register(CueSet cues) {
        cues.cue("air_catch", 1, KineticsPairCuesA::airCatch);
        cues.cue("anvil_sparks", 1, KineticsPairCuesA::anvilSparks);
        cues.cue("bone_blast", 1, KineticsPairCuesA::boneBlast);
        cues.cue("braced_recoil", 1, KineticsPairCuesA::bracedRecoil);
        cues.cue("bramble_grow", 11, KineticsPairCuesA::brambleGrow);
        cues.cue("bramble_wither", 1, KineticsPairCuesA::brambleWither);
        cues.cue("brewed_burst", 12, KineticsPairCuesA::brewedBurst);
        cues.cue("burning_lance", 1, KineticsPairCuesA::burningLance);
        cues.cue("carried_fall", 1, KineticsPairCuesA::carriedFall);
        cues.cue("charge_echo", 20, KineticsPairCuesA::chargeEcho);
        cues.cue("charge_rewind", 1, KineticsPairCuesA::chargeRewind);
        cues.cue("coil_unwind", 9, KineticsPairCuesA::coilUnwind);
        cues.cue("crater_smash", 1, KineticsPairCuesA::craterSmash);
        cues.cue("debt_tick", 1, KineticsPairCuesA::debtTick);
        cues.cue("depth_charge", 22, KineticsPairCuesA::depthCharge);
        cues.cue("depth_dive", 1, KineticsPairCuesA::depthDive);
        cues.cue("desperate_zone", 1, KineticsPairCuesA::desperateZone);
        cues.cue("driven_in", 8, KineticsPairCuesA::drivenIn);
        cues.cue("driven_shafts", 8, KineticsPairCuesA::drivenShafts);
        cues.cue("fire_transfer", 11, KineticsPairCuesA::fireTransfer);
        cues.cue("golem_anchor", 1, KineticsPairCuesA::golemAnchor);
        cues.cue("golem_charge", 1, KineticsPairCuesA::golemCharge);
        cues.cue("golem_land", 1, KineticsPairCuesA::golemLand);
        cues.cue("golem_launch", 1, KineticsPairCuesA::golemLaunch);
        cues.cue("guard_stack", 1, KineticsPairCuesA::guardStack);
        cues.cue("hot_ripple", 20, KineticsPairCuesA::hotRipple);
        cues.cue("hunting_mark", 1, KineticsPairCuesA::huntingMark);
        cues.cue("kicked_dust", 40, KineticsPairCuesA::kickedDust);
        cues.cue("lance_drain", 1, KineticsPairCuesA::lanceDrain);
        cues.cue("lance_rally", 1, KineticsPairCuesA::lanceRally);
        cues.cue("long_arm", 7, KineticsPairCuesA::longArm);
        cues.cue("lunge_bore", 4, KineticsPairCuesA::lungeBore);
        cues.cue("lunge_shade", 1, KineticsPairCuesA::lungeShade);
        cues.cue("makers_mark", 1, KineticsPairCuesA::makersMark);
        cues.cue("mapped_skate", 1, KineticsPairCuesA::mappedSkate);
        cues.cue("mount_surge", 1, KineticsPairCuesA::mountSurge);
        cues.cue("pack_brace", 1, KineticsPairCuesA::packBrace);
    }

    private static Vec3 offset(CueKit k, double fallbackY) {
        return new Vec3(k.number("dx", 0.0D), k.number("dy", fallbackY), k.number("dz", 0.0D));
    }

    private static void airCatch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.fishing_bobber.retrieve", 0.6D, 1.2D);
            k.sound("minecraft:entity.player.attack.knockback", 0.4D, 1.4D);
        }
    }

    private static void anvilSparks(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("forge_spark"), k.anchor(), heading.add(0.0D, 0.6D, 0.0D), 45.0D, 16, 0.2D, 0.45D);
            k.sound("minecraft:block.anvil.use", 0.5D, 1.6D);
            k.sound("minecraft:block.lava.pop", 0.4D, 1.2D);
        }
    }

    private static void boneBlast(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.bone_block.break", 0.9D, 0.7D);
            k.sound("minecraft:entity.skeleton.death", 0.4D, 1.4D);
        }
    }

    private static void bracedRecoil(CueKit k) {
        Vec3 look = k.look();
        if (k.at(0)) {
            k.cone(k.brush("mass_mote"), k.anchor(), look.multiply(-1.0D), 25.0D, 8, 0.1D, 0.2D);
            k.sound("minecraft:item.crossbow.shoot", 0.6D, 0.6D);
        }
    }

    private static void brambleGrow(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.sweet_berry_bush.place", 0.7D, 0.8D);
        }
        if (k.at(10)) {
            k.sound("minecraft:block.azalea_leaves.place", 0.5D, 0.9D);
        }
    }

    private static void brambleWither(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.sweet_berry_bush.break", 0.6D, 0.7D);
        }
    }

    private static void brewedBurst(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.brewing_stand.brew", 0.5D, 1.5D);
        }
        if (k.at(6)) {
            k.sound("minecraft:entity.splash_potion.break", 0.5D, 1.3D);
        }
    }

    private static void burningLance(CueKit k) {
    }

    private static void carriedFall(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:agility.phase_through", 0.6D, 0.8D);
        }
    }

    private static void chargeEcho(CueKit k) {
        if (k.every(10)) {
            k.sound("minecraft:block.note_block.hat", 0.25D, 0.7D);
        }
    }

    private static void chargeRewind(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.5D, 0.5D);
            k.sound("minecraft:item.trident.return", 0.5D, 1.4D);
        }
    }

    private static void coilUnwind(CueKit k) {
        int coils = Math.max(1, Math.min(6, k.integer("coils", 1)));
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.6D, 1.0D + 0.1D * coils);
        }
        if (k.at(8)) {
            k.sound("minecraft:block.chain.break", 0.5D, 1.2D);
        }
    }

    private static void craterSmash(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.9D, 0.6D);
            k.sound("minecraft:block.stone.break", 0.7D, 0.6D);
        }
    }

    private static void debtTick(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.note_block.hat", 0.4D, 0.6D);
        }
    }

    private static void depthCharge(CueKit k) {
        double surface = k.number("surface", -1.0D);
        CueKit.Brush bubble = k.brush("bubble_stream", "minecraft:bubble");
        if (k.at(0)) {
            k.sound("minecraft:entity.generic.explode", 0.5D, 0.6D);
            k.sound("minecraft:block.bubble_column.upwards_inside", 0.8D, 0.8D);
        }
        if (k.age() <= 6) {
            k.cone(bubble, k.anchor(), Vec3.UP, 18.0D, 4, 0.15D, 0.4D);
        }
        if (surface >= 0.0D) {
            int rise = (int) Math.min(12.0D, 2.0D + surface * 1.5D);
            Vec3 top = k.at(0.0D, surface + 0.05D, 0.0D);
            if (k.at(rise)) {
                k.point(k.brush("minecraft:splash"), top, new Vec3(0.0D, 0.2D, 0.0D));
                k.sound(Id.minecraft("entity.generic.splash"), top, 0.6D, 0.8D);
            }
        }
    }

    private static void depthDive(CueKit k) {
    }

    private static void desperateZone(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.knockback", 0.6D, 0.8D);
        }
    }

    private static void drivenIn(CueKit k) {
        if (k.at(5)) {
            k.sound("minecraft:entity.player.attack.strong", 0.6D, 0.7D);
        }
    }

    private static void drivenShafts(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.arrow.hit", 0.7D, 0.7D);
        }
        if (k.at(2)) {
            k.sound("minecraft:item.trident.hit", 0.5D, 0.8D);
        }
    }

    private static void fireTransfer(CueKit k) {
        Vec3 target = k.anchor();
        Vec3 hand = target.add(offset(k, 0.0D));
        Vec3 span = target.subtract(hand);
        Vec3 through = span.lengthSquared() > 1.0E-6D ? span.normalize() : k.heading();
        double bow = 0.35D * Math.min(1.0D, span.length() / 2.0D);
        if (k.at(0)) {
            k.sound("minecraft:item.firecharge.use", 0.6D, 1.1D);
        }
        if (k.age() <= 3) {
            int steps = k.count(6);
            for (int step = 0; step < steps; step++) {
                double t = (k.age() + (double) step / steps) / 4.0D;
                Vec3 spot = hand.add(span.multiply(t)).add(0.0D, Math.sin(Math.PI * t) * bow, 0.0D);
                k.point(k.brush("ember"), spot, new Vec3(k.gauss(0.01D), 0.02D, k.gauss(0.01D)));
                k.point(k.brush("forge_spark"), spot, through.multiply(0.06D).add(k.gauss(0.02D), 0.04D, k.gauss(0.02D)));
                if (step == steps - 1) {
                    k.point(k.brush("minecraft:flame"), spot, Vec3.ZERO);
                }
            }
        }
        if (k.at(4)) {
            k.cone(k.brush("forge_spark"), target, through.add(0.0D, 0.3D, 0.0D), 35.0D, 10, 0.15D, 0.35D);
            k.sound("minecraft:entity.blaze.shoot", 0.3D, 1.5D);
        }
    }

    private static void golemAnchor(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.chain_tension", 0.6D, 0.8D);
            k.sound("minecraft:entity.iron_golem.step", 0.5D, 1.3D);
        }
    }

    private static void golemCharge(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.1D, 0.0D), heading.multiply(-1.0D).add(0.0D, 0.4D, 0.0D), 35.0D, 8, 0.1D, 0.25D);
            k.sound("minecraft:entity.iron_golem.attack", 0.5D, 1.4D);
        }
    }

    private static void golemLand(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.iron_golem.damage", 0.5D, 1.5D);
            k.sound("adapt:kinetics.anvil_thud", 0.5D, 1.3D);
        }
    }

    private static void golemLaunch(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.iron_golem.attack", 0.6D, 1.6D);
        }
    }

    private static void guardStack(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.hit", 0.5D, 1.5D);
        }
    }

    private static void hotRipple(CueKit k) {
        double radius = Math.max(1.0D, k.number("radius", 3.0D));
        Vec3 floor = k.anchor();
        if (k.at(0)) {
            k.sound("minecraft:item.firecharge.use", 0.8D, 0.7D);
        }
        if (k.at(8)) {
            k.scatter(k.brush("brimstone"), floor, (int) Math.min(12.0D, 3.0D + radius * 1.5D), radius * 0.6D, 0.03D);
            k.sound("minecraft:block.fire.ambient", 0.6D, 1.0D);
        }
    }

    private static void huntingMark(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.experience_orb.pickup", 0.3D, 0.5D);
        }
    }

    private static void kickedDust(CueKit k) {
        double radius = k.number("radius", 2.0D);
        double strength = k.envelope(4, 14);
        if (k.at(0)) {
            k.sound("minecraft:block.sand.break", 0.8D, 0.7D);
        }
        if (k.every(3)) {
            for (int i = 0; i < k.count(5, strength); i++) {
                Vec3 spot = k.at(k.gauss(radius * 0.5D), 0.3D + k.random().nextDouble() * 1.6D, k.gauss(radius * 0.5D));
                k.point(k.dust(new Rgb(150, 128, 96), 2.2F), spot, new Vec3(k.gauss(0.01D), 0.01D, k.gauss(0.01D)));
            }
        }
    }

    private static void lanceDrain(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.wither.hurt", 0.3D, 1.8D);
        }
    }

    private static void lanceRally(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:event.raid.horn", 0.25D, 1.8D);
        }
    }

    private static void longArm(CueKit k) {
        if (k.at(4)) {
            k.sound("minecraft:block.enchantment_table.use", 0.5D, 1.5D);
        }
    }

    private static void lungeBore(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("rock_chip"), k.anchor(), heading.multiply(-1.0D), 40.0D, 14, 0.15D, 0.35D);
            k.sound("minecraft:block.stone.break", 0.7D, 0.8D);
        }
        if (k.at(3)) {
            k.sound("minecraft:block.deepslate.break", 0.5D, 0.9D);
        }
    }

    private static void lungeShade(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.phantom.flap", 0.3D, 0.6D);
        }
    }

    private static void makersMark(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.anvil.use", 0.2D, 1.9D);
        }
    }

    private static void mappedSkate(CueKit k) {
    }

    private static void mountSurge(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.1D, 0.0D), heading.multiply(-1.0D).add(0.0D, 0.5D, 0.0D), 40.0D, 14, 0.15D, 0.3D);
            k.sound("minecraft:entity.horse.gallop", 0.8D, 1.1D);
            k.sound("minecraft:entity.horse.angry", 0.4D, 1.3D);
        }
    }

    private static void packBrace(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.rooted_dirt.place", 0.6D, 0.7D);
        }
    }
}
