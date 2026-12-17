package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Vec3;

/** Rift's coded cues for taglocks, tethers, links to golems and pets, and the void saves. */
final class RiftLinkCues {
    private RiftLinkCues() {
    }

    static void register(CueSet cues) {
        cues.cue("remote_cargo", 1, RiftLinkCues::remoteCargo);
        cues.cue("retinue_rift", 1, RiftLinkCues::retinueRift);
        cues.cue("salvage_portkey", 1, RiftLinkCues::salvagePortkey);
        cues.cue("servant_gate", 1, RiftLinkCues::servantGate);
        cues.cue("shortcut_through_hell", 1, RiftLinkCues::shortcutThroughHell);
        cues.cue("slingshot_blink", 1, RiftLinkCues::slingshotBlink);
        cues.cue("splitting_arrival", 1, RiftLinkCues::splittingArrival);
        cues.cue("surface_shift", 1, RiftLinkCues::surfaceShift);
        cues.cue("surface_shift_breach", 1, RiftLinkCues::surfaceShiftBreach);
        cues.cue("taglock_bind", 1, RiftLinkCues::taglockBind);
        cues.cue("taglock_mark", 1, RiftLinkCues::taglockMark);
        cues.cue("taglock_shock", 3, RiftLinkCues::taglockShock);
        cues.cue("taglock_swap", 1, RiftLinkCues::taglockSwap);
        cues.cue("tear", 1, RiftLinkCues::tear);
        cues.cue("tether", 3, RiftLinkCues::tether);
        cues.cue("through_cut", 2, RiftLinkCues::throughCut);
        cues.cue("trail_pearl", 1, RiftLinkCues::trailPearl);
        cues.cue("tree_taglock", 1, RiftLinkCues::treeTaglock);
        cues.cue("void_escape", 2, RiftLinkCues::voidEscape);
        cues.cue("void_fade", 1, RiftLinkCues::voidFade);
        cues.cue("void_kip", 1, RiftLinkCues::voidKip);
        cues.cue("void_rations", 1, RiftLinkCues::voidRations);
        cues.cue("void_shell", 1, RiftLinkCues::voidShell);
        cues.cue("waystone", 40, RiftLinkCues::waystone);
    }

    /** The golem's chest hatch opens: its sound; the flying cargo is the read. */
    private static void remoteCargo(CueKit k) {
        k.sound("minecraft:block.ender_chest.open", 0.35D, 1.3D);
    }

    private static void retinueRift(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:entity.enderman.teleport", 0.5D, 0.7D);
        }
    }

    private static void salvagePortkey(CueKit k) {
        k.sound("minecraft:item.lodestone_compass.lock", 0.6D, 1.2D);
    }

    private static void servantGate(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:particle.soul_escape", 0.7D, 1.0D);
        }
    }

    private static void shortcutThroughHell(CueKit k) {
        Vec3 feet = k.at(0.0D, 0.05D, 0.0D);
        k.scatter(k.brush("adapt:brimstone"), feet, 2, 0.4D, 0.03D);
        k.sound("minecraft:item.firecharge.use", 0.4D, 1.4D);
    }

    private static void slingshotBlink(CueKit k) {
        k.sound("minecraft:item.crossbow.shoot", 0.55D, 1.3D);
    }

    private static void splittingArrival(CueKit k) {
        k.sound("minecraft:entity.player.attack.strong", 0.6D, 0.7D);
        k.sound("minecraft:block.deepslate.break", 0.7D, 0.7D);
    }

    private static void surfaceShift(CueKit k) {
        Vec3 path = RiftArt.path(k);
        Vec3 end = path == null ? k.at(0.0D, 2.6D, 0.0D) : k.anchor().add(path);
        k.scatter(k.brush("adapt:bubble_stream"), k.anchor().add(end.subtract(k.anchor()).multiply(0.5D)), 3, 0.3D, 0.04D);
        k.sound("minecraft:block.bubble_column.upwards_inside", 0.5D, 1.4D);
    }

    /** The player breaks the surface: the splash sound. */
    private static void surfaceShiftBreach(CueKit k) {
        k.sound("minecraft:entity.player.splash", 0.5D, 1.3D);
    }

    private static void taglockBind(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.respawn_anchor.charge", 0.55D, 1.4D);
        }
    }

    private static void taglockMark(CueKit k) {
        k.sound("minecraft:block.amethyst_block.chime", 0.5D, 1.3D);
    }

    /** The taglocked creature lands with a shock: an impact and a shard wave out to the shock radius. */
    private static void taglockShock(CueKit k) {
        Vec3 feet = k.at(0.0D, 0.1D, 0.0D);
        double radius = Math.max(0.5D, k.number("radius", 2.5D));
        if (k.at(0)) {
            k.point(k.brush(RiftArt.IMPACT), feet, Vec3.ZERO);
            k.sound("minecraft:entity.enderman.teleport", 0.75D, 1.35D);
        }
        if (k.at(1)) {
            RiftArt.wave(k, feet, radius * 0.5D, 20, radius * 0.1D);
        }
    }

    private static void taglockSwap(CueKit k) {
        k.sound("minecraft:entity.enderman.teleport", 0.5D, 1.1D);
    }

    private static void tear(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.3D, 1.6D);
        }
    }

    private static void tether(CueKit k) {
        Vec3 pearl = k.anchor();
        if (!k.attached()) {
            if (k.at(0)) {
                k.sound("minecraft:entity.ender_eye.launch", 0.65D, 1.25D);
            }
            return;
        }
        Vec3 target = k.entity("target");
        if (target == null) {
            return;
        }
        Vec3 end = target.add(0.0D, 0.9D, 0.0D);
        double length = end.distance(pearl);
        if (length < 0.2D) {
            return;
        }
    }

    private static void throughCut(CueKit k) {
        Vec3 at = k.anchor();
        if (k.at(0)) {
            k.sound("minecraft:entity.player.attack.sweep", 0.6D, 1.4D);
        }
        if (k.at(1)) {
            k.scatter(k.brush("adapt:blood_drop"), at, 3, 0.15D, 0.02D);
        }
    }

    private static void trailPearl(CueKit k) {
        if (k.attached()) {
            return;
        }
        k.scatter(k.brush("adapt:scent"), k.at(0.0D, 0.6D, 0.0D), 4, 0.6D, 0.02D);
        k.sound("minecraft:entity.fox.sniff", 0.5D, 1.0D);
    }

    private static void treeTaglock(CueKit k) {
        k.sound("minecraft:block.wood.break", 0.6D, 0.8D);
    }

    private static void voidEscape(CueKit k) {
        Vec3 chest = k.at(0.0D, 1.0D, 0.0D);
        if (k.at(0)) {
            k.sound("minecraft:entity.enderman.teleport", 0.6D, 0.8D);
        }
        if (k.at(1)) {
            k.sound("minecraft:block.glass.break", 0.35D, 1.6D);
            RiftArt.fling(k, chest, Vec3.UP, 80.0D, 4, 0.08D, 0.15D);
        }
    }

    /** The player fades into the void: its sound; the fade layer is the read. */
    private static void voidFade(CueKit k) {
        k.sound("minecraft:block.beacon.deactivate", 0.4D, 1.6D);
    }

    private static void voidKip(CueKit k) {
        k.sound("minecraft:entity.breeze.jump", 0.45D, 1.2D);
    }

    /** A pet is fed from the void: the eat sound; the flying food is the read. */
    private static void voidRations(CueKit k) {
        k.sound("minecraft:entity.generic.eat", 0.5D, 1.1D);
    }

    /** Rift Resistance is granted: its sound; the effect icon is the read. */
    private static void voidShell(CueKit k) {
        k.sound("minecraft:item.armor.equip_iron", 0.5D, 1.2D);
    }

    private static void waystone(CueKit k) {
        if (k.at(0)) {
            k.sound("minecraft:block.amethyst_block.chime", 0.25D, 1.2D);
        }
        if (k.every(10)) {
            k.point(k.brush(RiftArt.MOTE, "minecraft:portal"), k.anchor().add(k.gauss(0.1D), 0.0D, k.gauss(0.1D)),
                    new Vec3(0.0D, 0.02D, 0.0D));
        }
    }
}
