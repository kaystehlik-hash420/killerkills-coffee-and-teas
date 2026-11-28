package com.killerkill.coffeeteas.gametest;

import com.killerkill.coffeeteas.block.entity.KettleBlockEntity;
import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.tea.TeaEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class TeaGameTests {
    private static final BlockPos KETTLE = BlockPos.ZERO;

    private TeaGameTests() {}

    public static void noHeat(GameTestHelper helper) {
        place(helper, false);
        ServerPlayer player = player(helper);
        fill(helper, player);
        add(helper, player, new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES));
        ItemStack mug = new ItemStack(CoffeeTeasContent.MUG);
        use(helper, player, mug);
        KettleBlockEntity kettle = kettle(helper);
        helper.assertTrue(kettle.water() == KettleBlockEntity.SERVINGS, "water was consumed without heat");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(CoffeeTeasContent.MUG), "mug was replaced without heat");
        helper.succeed();
    }

    public static void emptyRefuses(GameTestHelper helper) {
        place(helper, true);
        ServerPlayer player = player(helper);
        ItemStack mug = new ItemStack(CoffeeTeasContent.MUG);
        use(helper, player, mug);
        helper.assertTrue(kettle(helper).water() == 0, "empty kettle gained water");
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(CoffeeTeasContent.MUG), "empty kettle poured");
        helper.succeed();
    }

    public static void fourPours(GameTestHelper helper) {
        place(helper, true);
        ServerPlayer player = player(helper);
        fill(helper, player);
        add(helper, player, new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES));
        for (int i = 0; i < KettleBlockEntity.SERVINGS; i++) {
            use(helper, player, new ItemStack(CoffeeTeasContent.MUG));
            helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(CoffeeTeasContent.GREEN_TEA), "pour " + i);
        }
        helper.assertTrue(kettle(helper).water() == 0, "kettle still has water");
        use(helper, player, new ItemStack(CoffeeTeasContent.MUG));
        helper.assertTrue(player.getItemInHand(InteractionHand.MAIN_HAND).is(CoffeeTeasContent.MUG), "fifth pour succeeded");
        helper.succeed();
    }

    public static void greenTea(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        ItemStack tea = new ItemStack(CoffeeTeasContent.GREEN_TEA);
        ItemStack result = tea.finishUsingItem(helper.getLevel(), player);
        MobEffectInstance regen = player.getEffect(MobEffects.REGENERATION);
        helper.assertTrue(regen != null, "missing regeneration");
        helper.assertTrue(regen.getAmplifier() == TeaEffects.AMPLIFIER, "regen amplifier");
        helper.assertTrue(
                regen.getDuration() <= TeaEffects.GREEN_DURATION && regen.getDuration() >= TeaEffects.GREEN_DURATION - 5,
                "regen duration " + regen.getDuration());
        helper.assertTrue(result.is(CoffeeTeasContent.MUG), "did not return a mug");
        helper.succeed();
    }

    public static void calmTea(GameTestHelper helper) {
        ServerPlayer player = player(helper);
        player.addEffect(new MobEffectInstance(MobEffects.POISON, 600, 0));
        player.addEffect(new MobEffectInstance(MobEffects.SPEED, 600, 0));
        new ItemStack(CoffeeTeasContent.CALM_TEA).finishUsingItem(helper.getLevel(), player);
        helper.assertTrue(player.getEffect(MobEffects.POISON) == null, "poison remained");
        helper.assertTrue(player.getEffect(MobEffects.SPEED) != null, "speed was removed");
        helper.succeed();
    }

    private static void place(GameTestHelper helper, boolean lit) {
        helper.setBlock(KETTLE, CoffeeTeasContent.KETTLE.defaultBlockState());
        helper.getLevel().setBlockAndUpdate(
                helper.absolutePos(KETTLE).below(),
                Blocks.CAMPFIRE.defaultBlockState().setValue(CampfireBlock.LIT, lit));
    }

    private static ServerPlayer player(GameTestHelper helper) {
        ServerPlayer player = helper.makeMockServerPlayerInLevel();
        player.setGameMode(GameType.SURVIVAL);
        player.getAbilities().instabuild = false;
        return player;
    }

    private static KettleBlockEntity kettle(GameTestHelper helper) {
        return (KettleBlockEntity) helper.getLevel().getBlockEntity(helper.absolutePos(KETTLE));
    }

    private static void fill(GameTestHelper helper, ServerPlayer player) {
        use(helper, player, new ItemStack(Items.WATER_BUCKET));
    }

    private static void add(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        use(helper, player, stack);
    }

    private static void use(GameTestHelper helper, ServerPlayer player, ItemStack stack) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(KETTLE);
        player.setItemInHand(InteractionHand.MAIN_HAND, stack);
        BlockState state = level.getBlockState(pos);
        state.useItemOn(stack, level, player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(pos), net.minecraft.core.Direction.UP, pos, false));
    }
}
