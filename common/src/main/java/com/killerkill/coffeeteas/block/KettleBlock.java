package com.killerkill.coffeeteas.block;

import com.killerkill.coffeeteas.block.entity.KettleBlockEntity;
import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.tea.KettleHeat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jspecify.annotations.Nullable;

public class KettleBlock extends BaseEntityBlock {
    public KettleBlock(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KettleBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!KettleHeat.isHot(level, pos)) {
            return;
        }
        level.addParticle(
                ParticleTypes.WHITE_SMOKE,
                pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                pos.getY() + 0.7,
                pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2,
                0.0,
                0.04,
                0.0);
    }

    @Override
    protected InteractionResult useItemOn(
            ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof KettleBlockEntity kettle)) {
            return InteractionResult.PASS;
        }
        if (stack.is(Items.WATER_BUCKET)) {
            if (!kettle.fill()) {
                return InteractionResult.PASS;
            }
            if (!player.hasInfiniteMaterials()) {
                player.setItemInHand(hand, new ItemStack(Items.BUCKET));
            }
            level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (stack.is(CoffeeTeasContent.MUG)) {
            Item drink = kettle.pourDrink();
            if (drink == null) {
                return InteractionResult.FAIL;
            }
            if (!player.hasInfiniteMaterials()) {
                stack.shrink(1);
            }
            ItemStack poured = new ItemStack(drink);
            if (stack.isEmpty()) {
                player.setItemInHand(hand, poured);
            } else if (!player.getInventory().add(poured)) {
                player.drop(poured, false, net.minecraft.util.Prediction.SERVER_ONLY);
            }
            level.playSound(null, pos, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        if (kettle.addIngredient(stack, !player.hasInfiniteMaterials())) {
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
