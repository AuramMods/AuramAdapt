package art.arcane.adapt.mod.fidelity.world;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SurfaceReturn {
    private SurfaceReturn() {}

    public static VoxelShape replacement(BlockBehaviour.BlockStateBase state, VoxelShape original,
                                         BlockGetter level, BlockPos pos, CollisionContext context) {
        if (SurfaceCollision.idle()) return null;
        return SurfaceCollision.shape((BlockState) state, level, pos, context, original);
    }
}
