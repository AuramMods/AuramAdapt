package art.arcane.adapt.client.fx.cues;

import art.arcane.adapt.client.fx.CueKit;

/** Rift's coded cues. */
public final class RiftCues {
    private RiftCues() {
    }

    public static void register(CueSet cues) {
        cues.cue("banked_globe_take", 1, RiftCues::bankedGlobeTake);
        RiftArrivalCues.register(cues);
        RiftGroundCues.register(cues);
        RiftLinkCues.register(cues);
    }

    private static void bankedGlobeTake(CueKit k) {
        k.sound("minecraft:entity.turtle.egg_crack", 0.7D, 1.3D);
    }
}
