package com.killerkill.coffeeteas.tea;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

public final class KettleHeat {
    private KettleHeat() {}

    public static boolean isHot(Level level, BlockPos kettlePos) {
        BlockPos below = kettlePos.below();
        BlockState state = level.getBlockState(below);
        if (state.getBlock() instanceof CampfireBlock) {
            return state.getValue(CampfireBlock.LIT);
        }
        if (state.is(Blocks.FIRE) || state.is(Blocks.SOUL_FIRE) || state.is(Blocks.MAGMA_BLOCK)) {
            return true;
        }
        return level.getFluidState(below).is(Fluids.LAVA) || level.getFluidState(below).is(Fluids.FLOWING_LAVA);
    }
}
