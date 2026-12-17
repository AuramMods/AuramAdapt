package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;
import art.arcane.adapt.platform.value.Id;
import art.arcane.adapt.platform.value.Rgb;
import art.arcane.adapt.platform.value.Vec3;

/** Axes's coded cues. */
public final class AxesCues {
    private static final Rgb BLOOD = new Rgb(150, 15, 25);
    private static final Rgb BARK = new Rgb(105, 75, 45);
    private static final Rgb DRIFTWOOD = new Rgb(160, 155, 145);
    private static final Rgb VOID = new Rgb(90, 30, 150);
    private static final Rgb STONE = new Rgb(130, 130, 130);

    private AxesCues() {
    }

    public static void register(CueSet cues) {
        felling(cues);
        swings(cues);
        throwing(cues);
        bark(cues);
        ground(cues);
        bodies(cues);
        AxesHitCues.register(cues);
    }

    /** Trees coming apart. */
    private static void felling(CueSet cues) {
        cues.cue("iris_pop", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.wood.break", 0.7D, 0.8D);
            }
        });
        cues.cue("chop", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:item.axe.strip", 0.7D, 0.9D);
            }
        });
        cues.cue("fell", 17, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("adapt:axes.trunk_crack", 0.8D, 0.8D);
            }
            if (k.at(9)) {
                k.sound("adapt:axes.trunk_land", 0.6D, 1.0D);
            }
        });
        cues.cue("leaf_fall", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.azalea_leaves.break", 0.6D, 1.0D);
            }
        });
        cues.cue("timberfall", 36, (CueKit k) -> {
            Vec3 away = CueKit.flat(k.vector("away", k.look()));
            Vec3 dir = away.lengthSquared() > 1.0E-6D ? away.normalize() : new Vec3(0.0D, 0.0D, 1.0D);
            int blocks = Math.max(1, k.integer("blocks", 8));
            double length = Math.min(12.0D, 3.0D + blocks * 0.25D);
            if (k.at(0)) {
                k.sound("adapt:axes.trunk_crack", 1.0D, 0.7D);
            }
            if (k.age() < 20 && k.every(2)) {
                double tip = Math.toRadians(90.0D * Math.min(1.0D, k.age() / 20.0D));
                Vec3 crown = k.anchor().add(dir.multiply(Math.sin(tip) * length)).add(0.0D, Math.cos(tip) * length, 0.0D);
                k.scatter(k.brush("adapt:leaf_fall", "minecraft:cherry_leaves"), crown, 3, 0.8D, 0.02D);
            }
            Vec3 landing = k.anchor().add(dir.multiply(length * 0.7D));
            if (k.at(20)) {
                k.cone(k.brush("adapt:woodchip", "minecraft:crit"), landing, Vec3.UP, 60.0D, 10, 0.15D, 0.35D);
                k.sound("adapt:axes.trunk_land", 1.0D, 0.8D);
            }
        });
        cues.cue("timber_frame", 18, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:item.axe.strip", 0.6D, 1.1D);
            }
            if (k.at(11)) {
                k.sound("minecraft:block." + (k.flag("planks") ? "wood.break" : "wood.place"), 0.5D, k.flag("planks") ? 1.4D : 1.0D);
            }
        });
        cues.cue("forest_keeper", 16, (CueKit k) -> {
            Vec3 from = k.vector("from", k.at(0.0D, 1.0D, 0.0D));
            if (k.age() < 8) {
                double t = k.age() / 7.0D;
                Vec3 at = from.add(k.anchor().subtract(from).multiply(t)).add(0.0D, Math.sin(Math.PI * t) * 0.8D, 0.0D);
                k.point(k.brush("adapt:sprout", "minecraft:happy_villager"), at, Vec3.ZERO);
            }
            if (k.at(8)) {
                k.cone(k.brush("adapt:pollen", "minecraft:happy_villager"), k.anchor(), Vec3.UP, 30.0D, 8, 0.05D, 0.12D);
                k.sound("minecraft:item.bone_meal.use", 0.7D, 1.1D);
            }
        });
        cues.cue("clearing_ring", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.amethyst_block.resonate", 0.5D, 1.4D);
            }
        });
        cues.cue("stump_lift", 11, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.rooted_dirt.break", 0.8D, 0.7D);
            }
            if (k.at(6)) {
                k.scatter(k.brush("adapt:rock_chip", "minecraft:crit"), k.at(0.0D, 0.3D, 0.0D), 8, 0.3D, 0.15D);
                k.sound("minecraft:block.gravel.break", 0.8D, 0.9D);
            }
            if (k.at(10)) {
                k.sound("minecraft:entity.experience_orb.pickup", 0.5D, 1.3D);
            }
        });
        cues.cue("pollard_sweep", 7, (CueKit k) -> {
            Vec3 facing = k.vector("direction", k.look());
            if (k.at(2)) {
                k.scatter(k.brush("adapt:leaf_fall", "minecraft:cherry_leaves"), k.at(0.0D, 0.6D, 0.0D).add(CueKit.flat(facing).multiply(1.4D)), 4, 0.5D, 0.03D);
            }
            if (k.at(0)) {
                k.sound("minecraft:entity.player.attack.sweep", 0.5D, 1.4D);
            }
            if (k.at(3)) {
                k.sound("minecraft:block.composter.fill", 0.5D, 1.2D);
            }
        });
    }

    /** Swings and their arcs. */
    private static void swings(CueSet cues) {
        cues.cue("cleave", 7, (CueKit k) -> {
            double radius = k.number("radius", 3.0D);
            double yaw = k.number("yaw", 0.0D);
            Vec3 facing = new Vec3(-Math.sin(Math.toRadians(yaw)), 0.0D, Math.cos(Math.toRadians(yaw)));
            if (k.at(3)) {
                k.scatter(k.brush("adapt:woodchip", "minecraft:crit"), k.at(0.0D, 1.0D, 0.0D).add(facing.multiply(radius * 0.8D)), 4, 0.4D, 0.08D);
            }
            if (k.at(0)) {
                k.sound("minecraft:entity.player.attack.sweep", 0.7D, 0.8D);
            }
        });
        cues.silent("blood_arc");
        cues.silent("red_arc");
        cues.cue("jet_cleave", 11, (CueKit k) -> {
            if (k.at(2)) {
                k.sound("minecraft:entity.player.splash", 0.6D, 1.2D);
            }
        });
        cues.cue("riposte_glint", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:item.trident.return", 0.4D, 1.8D);
            }
        });
        cues.cue("edge_sharp", 4, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:steel_spark", "minecraft:crit"), k.anchor(), k.look(), 30.0D, 8, 0.2D, 0.4D);
                k.sound("minecraft:item.trident.hit", 0.5D, 1.6D);
            }
        });
        cues.cue("edge_fire", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:item.firecharge.use", 0.4D, 1.4D);
            }
        });
        cues.silent("edge_knockback");
        cues.cue("edge_holy", 18, (CueKit k) -> {
            if (k.at(8)) {
                k.sound("minecraft:block.beacon.power_select", 0.4D, 1.8D);
            }
        });
        cues.cue("edge_loot", 10, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:xp_glint", "minecraft:wax_on"), k.anchor(), Vec3.UP, 45.0D, 6, 0.1D, 0.2D);
                k.sound("minecraft:entity.experience_orb.pickup", 0.4D, 1.6D);
            }
        });
        cues.cue("broken_brew", 8, (CueKit k) -> {
            if (k.at(0)) {
                k.scatter(k.dust(new Rgb(180, 210, 230), 0.8F), k.at(0.0D, 1.0D, 0.0D), 6, 0.25D, 0.1D);
                k.cone(k.brush("adapt:steel_spark", "minecraft:crit"), k.at(0.0D, 1.0D, 0.0D), Vec3.UP, 70.0D, 4, 0.1D, 0.2D);
                k.sound("minecraft:entity.splash_potion.break", 0.6D, 1.2D);
            }
        });
        cues.silent("greyed_brew");
    }

    /** Thrown axes, their trails and their returns. */
    private static void throwing(CueSet cues) {
        cues.cue("axe_throw", 1, (CueKit k) -> {
            Vec3 back = k.motion().multiply(-0.3D);
            k.point(k.brush("adapt:woodchip", "minecraft:crit"), k.anchor(), back.add(k.gauss(0.02D), 0.0D, k.gauss(0.02D)));
        });
        cues.silent("ranger_streak");
        cues.cue("borrowed_edge", 1, (CueKit k) -> {
            if (k.every(3)) {
                k.point(k.brush("adapt:ore_glint", "minecraft:enchant"), k.anchor(), Vec3.ZERO);
            }
        });
        cues.cue("book_flutter", 4, (CueKit k) -> {
            if (k.at(0) || k.at(3)) {
                k.sound("minecraft:item.book.page_turn", 0.6D, 1.2D);
            }
        });
        cues.cue("bounce", 6, (CueKit k) -> {
            Vec3 to = k.at(k.number("x", 0.0D), k.number("y", 0.0D), k.number("z", 0.0D));
            if (k.at(0)) {
                k.sound("minecraft:block.wood.hit", 0.7D, 1.3D + 0.1D * k.integer("bounce", 0));
            }
            double t = Math.min(1.0D, (k.age() + 1) / 5.0D);
            k.point(k.brush("adapt:woodchip", "minecraft:crit"), k.anchor().add(to.subtract(k.anchor()).multiply(t)), Vec3.ZERO);
        });
        cues.cue("wind_ring", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:entity.breeze.wind_burst", 0.6D, 1.2D);
            }
        });
        cues.cue("grave_ricochet", 8, (CueKit k) -> {
            Vec3 to = k.at(k.number("x", 0.0D), k.number("y", 0.0D), k.number("z", 0.0D));
            double t = Math.min(1.0D, (k.age() + 1) / 6.0D);
            Vec3 head = k.anchor().add(to.subtract(k.anchor()).multiply(t));
            k.point(k.brush("adapt:bone_shard", "minecraft:white_ash"), head, new Vec3(k.gauss(0.03D), 0.02D, k.gauss(0.03D)));
            k.point(k.brush("adapt:bone_dust", "minecraft:white_ash"), head, Vec3.ZERO);
            if (k.at(0)) {
                k.sound("minecraft:entity.skeleton.hurt", 0.5D, 1.4D);
            }
        });
        cues.silent("hatchet_rope");
        cues.cue("homing_tear", 12, (CueKit k) -> {
            Vec3 to = k.at(k.number("x", 0.0D), k.number("y", 0.0D), k.number("z", 0.0D));
            if (k.during(2, 9)) {
                double t = (k.age() - 2) / 7.0D;
                k.point(k.brush("adapt:pocket_rift", "minecraft:portal"), k.anchor().add(to.subtract(k.anchor()).multiply(t)), Vec3.ZERO);
                k.point(k.dust(VOID, 0.8F), k.anchor().add(to.subtract(k.anchor()).multiply(t)), Vec3.ZERO);
            }
            if (k.at(0)) {
                k.sound("minecraft:entity.enderman.teleport", 0.5D, 1.4D);
            }
        });
        cues.silent("void_trail");
        cues.cue("tear", 12, (CueKit k) -> {
            if (k.at(3)) {
                Id block = k.id("block", null);
                if (block != null) {
                    k.scatter(k.block(block), k.anchor(), 6, 0.3D, 0.05D);
                }
                k.sound("minecraft:entity.enderman.teleport", 0.4D, 1.6D);
            }
        });
        cues.cue("soul_tether", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:particle.soul_escape", 0.6D, 1.0D);
            }
        });
        cues.cue("linked_throw", 11, (CueKit k) -> {
            if (k.at(10)) {
                k.cone(k.brush("adapt:soul_wisp", "minecraft:sculk_soul"), k.anchor(), Vec3.UP, 50.0D, 6, 0.05D, 0.12D);
                k.sound("minecraft:item.trident.return", 0.6D, 1.2D);
            }
        });
        cues.cue("tidebound_return", 16, (CueKit k) -> {
            Vec3 back = k.motion().multiply(-0.5D);
            k.point(k.brush("adapt:tide_glint", "minecraft:bubble"), k.anchor(), back);
        });
        cues.cue("worldsplitter", 14, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:woodchip", "minecraft:crit"), k.anchor(), Vec3.UP, 50.0D, 10, 0.2D, 0.4D);
                k.cone(k.block(Id.minecraft("stone")), k.anchor(), Vec3.UP, 40.0D, 8, 0.15D, 0.3D);
                k.sound("minecraft:entity.generic.explode", 0.5D, 1.4D);
            }
        });
        cues.cue("splinter_burst", 1, (CueKit k) -> {
            Vec3 face = k.vector("direction", k.look()).multiply(-1.0D);
            if (k.at(0)) {
                k.cone(k.brush("adapt:woodchip", "minecraft:crit"), k.anchor(), face, 40.0D, 12, 0.15D, 0.35D);
                k.sound("minecraft:block.wood.break", 0.6D, 1.6D);
            }
        });
        cues.cue("board_catch", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:item.shield.block", 0.7D, 1.2D);
            }
        });
    }

    /** Bark plates and flakes. */
    private static void bark(CueSet cues) {
        cues.cue("bark_flake", 10, (CueKit k) -> {
            Vec3 to = k.at(k.number("x", 0.0D), k.number("y", 0.0D), k.number("z", 0.0D));
            double t = k.progress();
            Vec3 at = k.anchor().add(to.subtract(k.anchor()).multiply(t)).add(0.0D, Math.sin(Math.PI * t) * 1.0D, 0.0D);
            k.point(k.brush("adapt:bark", "minecraft:crit"), at, Vec3.ZERO);
            if (k.at(9)) {
                k.sound("minecraft:block.wood.place", 0.4D, 1.4D);
            }
        });
        cues.cue("bark_kick", 6, (CueKit k) -> {
            int stacks = Math.max(1, k.integer("stacks", 3));
            if (k.at(0)) {
                k.scatter(k.brush("adapt:bark", "minecraft:crit"), k.at(0.0D, 0.1D, 0.0D), Math.min(8, 2 + stacks), 0.3D, 0.1D);
                k.sound("minecraft:block.wood.step", 0.6D, 0.8D);
            }
        });
        cues.cue("bark_shed", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.scatter(k.brush("adapt:bark", "minecraft:crit"), k.at(0.0D, 1.1D, 0.0D), 6, 0.35D, 0.08D);
                k.sound("minecraft:block.wood.break", 0.5D, 1.2D);
            }
        });
        cues.cue("bone_bark", 8, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:bark", "minecraft:crit"), k.anchor(), Vec3.UP, 70.0D, 5, 0.1D, 0.25D);
                k.cone(k.brush("adapt:bone_shard", "minecraft:white_ash"), k.anchor(), Vec3.UP, 70.0D, 5, 0.1D, 0.25D);
                k.sound("minecraft:block.bone_block.break", 0.6D, 1.1D);
            }
        });
        cues.cue("driftwood", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.scatter(k.dust(DRIFTWOOD, 1.0F), k.at(0.0D, 1.0D, 0.0D), 6, 0.4D, 0.03D);
                k.sound("minecraft:block.wood.hit", 0.5D, 0.9D);
            }
        });
        cues.cue("plate_to_shield", 6, (CueKit k) -> {
            if (k.at(5)) {
                k.sound("minecraft:block.wood.place", 0.5D, 1.1D);
            }
        });
        cues.cue("sap_full", 7, (CueKit k) -> {
            if (k.at(6)) {
                k.sound("minecraft:item.bottle.fill", 0.6D, 0.9D);
            }
        });
        cues.cue("growth_ring", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.wood.hit", 0.4D, 0.7D);
            }
        });
        cues.cue("forest_shimmer", 6, (CueKit k) -> {
            if (k.at(5)) {
                k.sound("minecraft:block.azalea.place", 0.5D, 1.2D);
            }
        });
        cues.cue("heal_motes", 12, (CueKit k) -> {
            Vec3 to = k.at(k.number("x", 0.0D), k.number("y", 0.0D), k.number("z", 0.0D));
            double t = k.progress();
            k.point(k.brush("adapt:blood_mote", "minecraft:damage_indicator"), k.anchor().add(to.subtract(k.anchor()).multiply(t)), Vec3.ZERO);
            k.point(k.dust(BLOOD, 0.6F), k.anchor().add(to.subtract(k.anchor()).multiply(Math.max(0.0D, t - 0.1D))), Vec3.ZERO);
        });
    }

    /** Ground smashes and the ripples they throw. */
    private static void ground(CueSet cues) {
        cues.cue("ground_smash", 10, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:rock_chip", "minecraft:crit"), k.anchor(), Vec3.UP, 70.0D, 8, 0.15D, 0.35D);
                k.cone(k.brush("adapt:rock_chip", "minecraft:crit"), CueMotifs.ahead(k, 1.8D, 0.1D), Vec3.UP, 35.0D, 6, 0.2D, 0.35D);
                k.sound("minecraft:entity.generic.explode", 0.5D, 1.6D);
            }
        });
        cues.silent("dive_land");
        cues.cue("cinder_wave", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.fire.ambient", 0.8D, 0.7D);
            }
        });
        cues.cue("ember_trail", 20, (CueKit k) -> {
            k.point(k.brush("adapt:ember", "minecraft:flame"), k.at(k.gauss(0.2D), 0.5D + k.gauss(0.2D), k.gauss(0.2D)), k.motion().multiply(-0.3D));
            if (k.every(4)) {
                k.point(k.brush("minecraft:smoke"), k.at(0.0D, 0.8D, 0.0D), new Vec3(0.0D, 0.04D, 0.0D));
            }
        });
        cues.cue("dirt_ripple", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.rooted_dirt.place", 0.8D, 0.7D);
            }
        });
        cues.cue("rebound", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:entity.generic.explode", 0.4D, 1.8D);
            }
        });
        cues.cue("golem_slam", 8, (CueKit k) -> {
            if (k.at(0)) {
                k.cone(k.brush("adapt:rock_chip", "minecraft:crit"), k.anchor(), Vec3.UP, 60.0D, 5, 0.1D, 0.2D);
                k.sound("minecraft:entity.iron_golem.attack", 0.6D, 1.6D);
            }
        });
        cues.cue("clock_ring", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.note_block.hat", 0.5D, 0.6D);
            }
        });
        cues.silent("slowing_clock");
        cues.cue("dust_trail", 40, (CueKit k) -> {
            double strength = k.envelope(2, 8);
            if (k.count(1, strength) > 0) {
                k.point(k.brush("adapt:scuff", "minecraft:poof"), k.at(k.gauss(0.15D), 0.05D, k.gauss(0.15D)), k.motion().multiply(-0.2D).add(0.0D, 0.02D, 0.0D));
            }
            if (k.at(0)) {
                k.sound("minecraft:block.gravel.step", 0.5D, 1.3D);
            }
        });
        cues.cue("blood_ground_trail", 1, (CueKit k) -> {
            if (k.every(3)) {
                k.point(k.brush("adapt:blood_drop", "minecraft:damage_indicator"), k.at(k.gauss(0.15D), 0.05D, k.gauss(0.15D)), Vec3.ZERO);
            }
        });
    }

    /** Effects on players and creatures for the P3 rows. */
    private static void bodies(CueSet cues) {
        cues.cue("shield_split", 8, (CueKit k) -> {
            Vec3 face = k.vector("direction", k.look()).multiply(-1.0D);
            Vec3 shield = k.anchor().add(face.multiply(0.4D));
            if (k.at(0)) {
                k.cone(k.brush("adapt:woodchip", "minecraft:crit"), shield, face, 45.0D, 10, 0.15D, 0.3D);
                k.sound("minecraft:item.shield.break", 0.6D, 1.2D);
            }
        });
        cues.cue("stone_plate", 8, (CueKit k) -> {
            if (k.at(0)) {
                k.scatter(k.dust(STONE, 1.2F), k.at(0.0D, 1.1D, 0.0D), 6, 0.45D, 0.03D);
                k.sound("minecraft:block.stone.place", 0.6D, 1.2D);
            }
        });
        cues.cue("glint_wipe", 1, (CueKit k) -> {
            if (k.at(0)) {
                k.sound("minecraft:block.enchantment_table.use", 0.4D, 0.6D);
            }
        });
        cues.cue("charred_bark", 20, (CueKit k) -> {
            if (k.every(3)) {
                k.point(k.brush("adapt:ember", "minecraft:flame"), k.at(k.gauss(0.3D), 0.6D + k.random().nextDouble() * 1.0D, k.gauss(0.3D)), new Vec3(0.0D, 0.03D, 0.0D));
                k.point(k.dust(new Rgb(30, 25, 20), 0.8F), k.at(k.gauss(0.3D), 1.0D, k.gauss(0.3D)), new Vec3(0.0D, -0.02D, 0.0D));
            }
        });
        cues.cue("mill_split", 12, (CueKit k) -> {
            Vec3 to = k.entity("target");
            if (to == null) {
                return;
            }
            Vec3 chest = to.add(0.0D, 1.0D, 0.0D);
            double t = k.progress();
            Vec3 at = k.anchor().add(chest.subtract(k.anchor()).multiply(t)).add(0.0D, Math.sin(Math.PI * t) * 0.8D, 0.0D);
            if (t < 0.5D) {
                k.point(k.dust(BARK, 1.2F), at, Vec3.ZERO);
            } else {
                Vec3 side = CueKit.side(chest.subtract(k.anchor()));
                k.point(k.dust(new Rgb(200, 165, 110), 0.9F), at.add(side.multiply(0.15D)), Vec3.ZERO);
                k.point(k.dust(new Rgb(200, 165, 110), 0.9F), at.add(side.multiply(-0.15D)), Vec3.ZERO);
            }
            if (k.at(6)) {
                k.scatter(k.brush("adapt:sawdust", "minecraft:white_ash"), at, 4, 0.1D, 0.02D);
                k.sound("minecraft:item.axe.strip", 0.4D, 1.6D);
            }
        });
    }
}
