package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** Kinetics' kernel and adaptation cues: hops, bounces, dives, braces, lunges and shocks. */
final class KineticsMoveCues {
    private static final Rgb HEAT = new Rgb(255, 140, 50);
    private static final Rgb RUBBLE = new Rgb(124, 112, 100);
    private static final Rgb PALE = new Rgb(229, 201, 186);
    /** Blocks per tick below which a body counts as at rest. */
    private static final double REST_SPEED = 0.05D;

    private KineticsMoveCues() {
    }

    static void register(CueSet cues) {
        cues.cue("moon_hop", 8, KineticsMoveCues::moonHop);
        cues.cue("bounce", 1, KineticsMoveCues::bounce);
        cues.cue("cushion", 1, KineticsMoveCues::cushion);
        cues.cue("skate", 1, KineticsMoveCues::skate);
        cues.cue("skate_brake", 1, KineticsMoveCues::skateBrake);
        cues.cue("dive", 1, KineticsMoveCues::dive);
        cues.cue("hang", 1, KineticsMoveCues::hang);
        cues.cue("mass_shift", 10, KineticsMoveCues::massShift);
        cues.cue("planted", 1, KineticsMoveCues::planted);
        cues.cue("meteor", 60, KineticsMoveCues::meteor);
        cues.cue("windburst", 1, KineticsMoveCues::windburst);
        cues.cue("brace", 1, KineticsMoveCues::brace);
        cues.cue("spring", 1, KineticsMoveCues::spring);
        cues.silent("reach_arc");
        cues.cue("charge", 1, KineticsMoveCues::charge);
        cues.cue("lunge", 1, KineticsMoveCues::lunge);
        cues.cue("conductor_surge", 1, KineticsMoveCues::conductorSurge);
        cues.cue("hoof_impact", 1, KineticsMoveCues::hoofImpact);
        cues.cue("dead_zone", 1, KineticsMoveCues::deadZone);
        cues.cue("comet", 44, KineticsMoveCues::comet);
        cues.cue("momentum_bank", 9, KineticsMoveCues::momentumBank);
        cues.cue("impact", 1, KineticsMoveCues::impact);
        cues.cue("glint", 6, KineticsMoveCues::glint);
        cues.cue("riposte", 1, KineticsMoveCues::riposte);
    }

    private static void moonHop(CueKit k) {
        if (k.at(0)) {
            Vec3 front = CueMotifs.ahead(k, 1.6D, 0.2D);
            Vec3 side = CueKit.side(k.heading());
            double lift = 0.08D + 0.04D * Math.max(0.0D, 1.0D - k.number("gravity", 0.5D));
            for (int i = -2; i <= 2; i++) {
                k.point(k.brush("mass_mote"), front.add(side.multiply(0.35D * i)), new Vec3(0.0D, lift, 0.0D));
            }
            k.sound("minecraft:entity.breeze.jump", 0.4D, 0.7D);
        }
    }

    private static void bounce(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.rubber_thud", 0.7D, 1.0D);
        }
    }

    private static void cushion(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.wool.fall", 0.6D, 0.8D);
        }
    }

    private static void skate(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.chain.step", 0.15D, 1.8D);
        }
    }

    private static void skateBrake(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, 0.05D, 0.0D).add(heading.multiply(0.3D)), heading.add(0.0D, 0.5D, 0.0D), 30.0D, 12, 0.15D,
                    0.3D);
            k.sound("minecraft:block.gravel.step", 0.6D, 0.8D);
            k.sound("minecraft:block.grindstone.use", 0.25D, 1.6D);
        }
    }

    private static void dive(CueKit k) {
        Vec3 motion = k.motion();
        double speed = motion.length();
        double pace = Math.min(3.0D, speed);
        double moving = Math.max(0.0D, Math.min(1.0D, (speed - REST_SPEED) / 0.5D));
        double strength = k.envelope(8, 0) * moving;
        Vec3 body = k.at(0.0D, 0.9D, 0.0D);
        k.loop("adapt:kinetics.wind_loop", Math.min(0.7D, 0.12D + pace * 0.25D), 0.9D + Math.min(0.7D, pace * 0.3D));
        if (k.at(0)) {
            k.sound("minecraft:entity.phantom.swoop", 0.5D, 1.4D);
        }
        if (strength <= 0.0D) {
            return;
        }
        Vec3 fall = motion.multiply(1.0D / speed);
        boolean own = k.firstPersonActor();
        Vec3 first = CueKit.side(fall);
        Vec3 second = fall.cross(first).normalize();
        CueKit.Brush streak = k.brush("speedline");
        int streaks = k.count(own ? 8 : 4, strength);
        for (int i = 0; i < streaks; i++) {
            double angle = k.random().nextDouble() * Math.PI * 2.0D;
            double radius = own ? 1.7D + k.random().nextDouble() * 0.9D : 0.4D + k.random().nextDouble() * 0.5D;
            double lead = own ? pace * (2.0D + k.random().nextDouble() * 4.0D) : -k.random().nextDouble() * 1.4D;
            Vec3 head = body.add(first.multiply(Math.cos(angle) * radius)).add(second.multiply(Math.sin(angle) * radius))
                    .add(fall.multiply(lead));
            k.streak(streak, head, fall.multiply(-1.0D));
        }
    }

    private static void hang(CueKit k) {
        double strength = k.envelope(10, 0);
        boolean own = k.firstPersonActor();
        double radius = own ? 1.2D : 0.75D;
        Vec3 motion = k.motion();
        double speed = motion.length();
        Vec3 ahead = own && speed > REST_SPEED ? motion.multiply(Math.min(8.0D, 5.0D / speed)) : Vec3.ZERO;
        k.loop("adapt:kinetics.wind_loop", 0.16D, 0.55D);
        if (k.at(0)) {
            k.sound("minecraft:item.armor.equip_elytra", 0.5D, 0.8D);
        }
        CueKit.Brush glint = k.brush("ore_glint").tint(PALE);
        if (own && speed > REST_SPEED) {
            int rungs = k.count(4, strength);
            for (int strand = 0; strand < 3; strand++) {
                for (int rung = 0; rung < rungs; rung++) {
                    double step = (double) rung / rungs;
                    Vec3 spoke = CueKit.turn(new Vec3(radius, 0.0D, 0.0D), (k.age() + step) * 24.0D + strand * 120.0D);
                    k.point(glint, k.at(spoke.x(), 0.1D, spoke.z()).add(ahead).add(motion.multiply(step)), Vec3.ZERO);
                }
            }
        } else if (k.every(2)) {
            int strands = k.count(2, strength);
            for (int strand = 0; strand < strands; strand++) {
                Vec3 spoke = CueKit.turn(new Vec3(radius, 0.0D, 0.0D), k.age() * 9.0D + strand * 180.0D);
                k.point(glint, k.at(spoke.x(), 0.1D, spoke.z()), Vec3.ZERO);
            }
        }
        if (k.every(own ? 3 : 5) && k.count(1, strength) > 0) {
            Vec3 spoke = CueKit.turn(new Vec3(radius * 0.7D, 0.0D, 0.0D), k.random().nextDouble() * 360.0D);
            k.point(k.brush("gust"), k.at(spoke.x(), -0.3D, spoke.z()).add(ahead), new Vec3(0.0D, 0.07D, 0.0D));
        }
    }

    private static void massShift(CueKit k) {
        int form = k.integer("form", 0);
        boolean pocket = form == 2;
        boolean titan = form == 1;
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.resonate", 0.6D, pocket ? 1.6D : titan ? 0.6D : 1.0D);
        }
        if (k.at(4)) {
            k.sound(pocket ? "minecraft:block.amethyst_cluster.step" : "minecraft:block.anvil.land", 0.3D, pocket ? 1.8D : titan ? 0.5D : 0.9D);
        }
    }

    private static void planted(CueKit k) {
        if (k.flag("release")) {
            k.sound("minecraft:block.chain.break", 0.3D, 1.25D);
        } else {
            k.sound("adapt:kinetics.chain_tension", 0.5D, 0.9D);
        }
    }

    private static void meteor(CueKit k) {
        double fall = -k.motion().y();
        double cap = k.number("cap", 3.0D);
        if (k.age() > 2 && fall < 0.05D) {
            return;
        }
        double heat = Math.max(0.0D, Math.min(1.0D, (fall - 0.6D) / Math.max(0.1D, cap - 0.6D)));
        if (heat <= 0.0D) {
            return;
        }
        if (k.every(2)) {
            k.cone(k.dust(HEAT, 1.2F), k.at(0.0D, 0.2D, 0.0D), Vec3.UP, 25.0D, (int) Math.round(3 * heat), 0.05D, 0.15D);
        }
        if (k.every(10)) {
            k.sound("minecraft:entity.blaze.burn", (float) (0.2D + 0.3D * heat), 0.6D + 0.4D * heat);
        }
    }

    private static void windburst(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.breeze.wind_burst", 0.8D, 0.8D);
        }
    }

    private static void brace(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.shield.block", 0.7D, 0.8D);
        }
    }

    private static void spring(CueKit k) {
        if (k.at(0)) {
            k.sound("adapt:kinetics.rubber_thud", 0.6D, 1.4D);
        }
    }

    /** A point on the reach cap {@code degrees} to the side of the aim, its ends lifting a little from the middle. */
    private static void charge(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:item.trident.riptide_1", 0.5D, 1.3D);
        }
    }

    private static void lunge(CueKit k) {
        Vec3 direction = k.vector("direction", k.look());
        if (k.at(0)) {
            k.cone(k.brush("gust"), k.at(0.0D, 1.0D, 0.0D), direction.multiply(-1.0D), 30.0D, 8, 0.1D, 0.25D);
            k.sound("minecraft:entity.player.attack.sweep", 0.6D, 0.9D);
            k.sound("minecraft:item.trident.riptide_1", 0.4D, 1.4D);
        }
    }

    /** Lunge Conductor's surge: a pale coil wound along the lunge that unwinds forward in shrinking rings. */
    private static void conductorSurge(CueKit k) {
        Vec3 direction = k.vector("direction", k.look());
        Vec3 along = direction.lengthSquared() > 1.0E-6D ? direction.normalize() : k.look();
        if (k.at(0)) {
            k.cone(k.brush("gust"), k.anchor(), along.multiply(-1.0D), 25.0D, 4, 0.08D, 0.18D);
            k.sound("minecraft:item.trident.riptide_1", 0.35D, 1.6D);
            k.sound("minecraft:entity.player.attack.sweep", 0.4D, 1.3D);
        }
    }

    private static void hoofImpact(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.at(0.0D, -0.7D, 0.0D), heading.add(0.0D, 0.6D, 0.0D), 40.0D, 12, 0.15D, 0.3D);
            k.sound("minecraft:entity.horse.step", 0.8D, 0.7D);
            k.sound("minecraft:entity.player.attack.knockback", 0.6D, 0.8D);
        }
    }

    private static void deadZone(CueKit k) {
        Vec3 shove = k.vector("direction", k.heading());
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.anchor(), shove, 25.0D, 16, 0.25D, 0.5D);
            k.sound("minecraft:entity.player.attack.knockback", 0.8D, 0.7D);
        }
    }

    private static void comet(CueKit k) {
        double radius = k.number("radius", 3.0D);
        boolean titan = k.integer("form", 0) == 1;
        Vec3 ground = k.anchor();
        if (k.at(0)) {
            k.scatter(k.brush("rock_chip").tint(RUBBLE), ground.add(0.0D, 0.1D, 0.0D), titan ? 12 : 6, radius * 0.3D, 0.3D);
            k.sound("minecraft:entity.generic.explode", 0.5D, titan ? 0.6D : 0.8D);
            k.sound("adapt:kinetics.anvil_thud", 0.8D, 0.7D);
        }
    }

    private static void momentumBank(CueKit k) {
        double bank = k.number("bank", 1.0D);
        if (k.at(0)) {
            k.sound("adapt:kinetics.anvil_thud", 0.5D, 1.2D + Math.min(0.6D, bank * 0.1D));
        }
    }

    private static void impact(CueKit k) {
        Vec3 heading = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("dustwave"), k.anchor(), heading, 50.0D, 10, 0.12D, 0.3D);
            k.sound("minecraft:entity.player.attack.strong", 0.8D, 0.8D);
        }
    }

    private static void glint(CueKit k) {
        Vec3 thrust = k.heading();
        if (k.at(0)) {
            k.cone(k.brush("steel_spark"), k.anchor(), thrust.add(0.0D, 0.2D, 0.0D), 22.0D, 10, 0.25D, 0.5D);
            k.sound("minecraft:entity.player.attack.crit", 0.4D, 1.6D);
            k.sound("minecraft:item.trident.hit", 0.4D, 1.3D);
        }
    }

    /** A point {@code t} of the way, -1 to 1, along a rising crescent across {@code face} that bows back from the thrust. */
    private static void riposte(CueKit k) {
        int ticks = Math.max(1, k.integer("ticks", 30));
        double left = 1.0D - (double) k.age() / ticks;
        if (left <= 0.0D) {
            return;
        }
        if (k.at(0)) {
            k.sound("minecraft:item.trident.return", 0.3D, 1.7D);
        }
    }
}
