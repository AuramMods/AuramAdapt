package art.arcane.adapt.mod.mixin.fidelity;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockBehaviour.BlockStateBase.class)
public abstract class SurfaceCollisionEvents {
    // Mixin selects the mapped RETURN site and orders it with the other mods' hooks.
    // SurfaceReturnPlugin replaces this call with the conditional return.
    @ModifyReturnValue(method = "getCollisionShape(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/phys/shapes/CollisionContext;)Lnet/minecraft/world/phys/shapes/VoxelShape;",
        at = @At("RETURN"))
    private VoxelShape adapt$surfaceReturnSite(VoxelShape original) {
        return original;
    }
}
