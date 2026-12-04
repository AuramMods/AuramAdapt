package art.arcane.adapt.forge.client;

import art.arcane.adapt.client.fx.cues.DiscoveryCues;
import com.legacy.lucent.api.EntityBrightnessMap;
import com.legacy.lucent.api.VecTransformer;
import com.legacy.lucent.api.plugin.ILucentPlugin;
import com.legacy.lucent.api.plugin.LucentPlugin;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

@LucentPlugin
public final class DiscoveryLucentPlugin implements ILucentPlugin {
    private static final int MAX_PULSES = 8;
    private volatile List<Pulse> pulses = List.of();

    public DiscoveryLucentPlugin() {
        DiscoveryCues.installDiscoveryLight(this::pulse);
    }

    @Override
    public String ownerModID() {
        return "adapt";
    }

    private void pulse(art.arcane.adapt.platform.value.Vec3 anchor, boolean entity) {
        LocalPlayer player = Minecraft.getInstance().player;
        ClientLevel level = Minecraft.getInstance().level;
        if (player == null || level == null) {
            return;
        }
        Vec3 position = new Vec3(anchor.x(), anchor.y(), anchor.z());
        Vec3 source = entity ? position : blockSource(player, position);
        long now = System.nanoTime();
        List<Pulse> active = new ArrayList<>(MAX_PULSES);
        active.add(new Pulse(new WeakReference<>(level), source, new VecTransformer.Direct(source), now));
        for (Pulse current : pulses) {
            if (current.level().get() == level && DiscoveryPulse.level(now - current.started()) > 0
                    && !source.equals(current.position()) && active.size() < MAX_PULSES) {
                active.add(current);
            }
        }
        pulses = List.copyOf(active);
    }

    private static Vec3 blockSource(LocalPlayer player, Vec3 center) {
        BlockPos block = BlockPos.containing(center);
        Vec3 eyes = player.getEyePosition();
        var hit = player.level().clip(new ClipContext(eyes, center, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
        Vec3 towardEyes = eyes.subtract(center);
        Direction face = hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(block)
                ? hit.getDirection() : Direction.getNearest(towardEyes.x, towardEyes.y, towardEyes.z);
        return Vec3.atCenterOf(block.relative(face));
    }

    @Override
    public void getAdditionalEntityLightLevels(EntityBrightnessMap brightness) {
        if (!(brightness.getEntity() instanceof LocalPlayer player)) {
            return;
        }
        long now = System.nanoTime();
        for (Pulse pulse : pulses) {
            int level = DiscoveryPulse.level(now - pulse.started());
            if (level > 0 && pulse.level().get() == player.level()) {
                brightness.add(pulse.source(), level);
            }
        }
    }

    private record Pulse(WeakReference<ClientLevel> level, Vec3 position, VecTransformer.Direct source, long started) {
    }
}
