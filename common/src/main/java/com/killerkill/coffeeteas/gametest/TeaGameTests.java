package com.killerkill.coffeeteas.gametest;

import com.killerkill.coffeeteas.Constants;
import com.killerkill.coffeeteas.ModPresence;
import com.killerkill.coffeeteas.block.TeaBushBlock;
import com.killerkill.coffeeteas.block.entity.KettleBlockEntity;
import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.tea.TeaEffects;
import java.nio.charset.StandardCharsets;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.datafixers.util.Either;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.commands.FillBiomeCommand;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Compostable;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.CampfireCookingRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.trading.VillagerTrade;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class TeaGameTests {
    private static final BlockPos KETTLE = BlockPos.ZERO;

    private TeaGameTests() {}

    public static void modPresenceFlag(GameTestHelper helper) {
        ModPresence.reset();
        helper.assertTrue(!ModPresence.present(), "flag started set");
        ModPresence.set(true);
        helper.assertTrue(ModPresence.present(), "flag did not set");
        ModPresence.reset();
        helper.assertTrue(!ModPresence.present(), "flag did not reset");
        helper.succeed();
    }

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

    public static void creativeKeepsIngredient(GameTestHelper helper) {
        place(helper, true);
        ServerPlayer player = player(helper);
        player.setGameMode(GameType.CREATIVE);
        player.getAbilities().instabuild = true;
        fill(helper, player);
        ItemStack leaves = new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES, 3);
        use(helper, player, leaves);
        helper.assertTrue(leaves.getCount() == 3, "creative lost fresh leaves");
        use(helper, player, new ItemStack(CoffeeTeasContent.MUG));
        helper.assertTrue(kettle(helper).water() == KettleBlockEntity.SERVINGS - 1, "creative pour failed");
        helper.succeed();
    }

    public static void blackAndGlow(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper);
        new ItemStack(CoffeeTeasContent.BLACK_TEA).finishUsingItem(level, player);
        MobEffectInstance absorption = player.getEffect(MobEffects.ABSORPTION);
        helper.assertTrue(absorption != null && absorption.getAmplifier() == TeaEffects.AMPLIFIER, "absorption");
        helper.assertTrue(near(absorption.getDuration(), TeaEffects.BLACK_DURATION), "absorption duration " + absorption.getDuration());
        new ItemStack(CoffeeTeasContent.GLOW_TEA).finishUsingItem(level, player);
        MobEffectInstance vision = player.getEffect(MobEffects.NIGHT_VISION);
        helper.assertTrue(vision != null && vision.getAmplifier() == TeaEffects.AMPLIFIER, "night vision");
        helper.assertTrue(near(vision.getDuration(), TeaEffects.GLOW_DURATION), "night vision duration " + vision.getDuration());
        helper.succeed();
    }

    public static void growAndHarvest(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = player(helper);
        BlockPos below = helper.absolutePos(KETTLE).below();
        level.setBlockAndUpdate(below, Blocks.GRASS_BLOCK.defaultBlockState());
        ItemStack seeds = new ItemStack(CoffeeTeasContent.TEA_SEEDS);
        player.setItemInHand(InteractionHand.MAIN_HAND, seeds);
        seeds.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atCenterOf(below), net.minecraft.core.Direction.UP, below, false)));
        BlockPos bush = helper.absolutePos(KETTLE);
        helper.assertTrue(level.getBlockState(bush).is(CoffeeTeasContent.TEA_BUSH), "seeds did not plant");
        helper.assertTrue(level.getBlockState(bush).getValue(TeaBushBlock.AGE) == 0, "planted bush was not a seedling");
        ItemStack bonemeal = new ItemStack(Items.BONE_MEAL, 8);
        player.setItemInHand(InteractionHand.MAIN_HAND, bonemeal);
        BlockHitResult onBush = new BlockHitResult(Vec3.atCenterOf(bush), net.minecraft.core.Direction.UP, bush, false);
        for (int i = 0; i < TeaBushBlock.MAX_AGE; i++) {
            bonemeal.useOn(new UseOnContext(player, InteractionHand.MAIN_HAND, onBush));
        }
        helper.assertTrue(level.getBlockState(bush).getValue(TeaBushBlock.AGE) == TeaBushBlock.MAX_AGE, "bush did not mature");
        level.getBlockState(bush).useWithoutItem(level, player, new BlockHitResult(Vec3.atCenterOf(bush), net.minecraft.core.Direction.UP, bush, false));
        helper.assertTrue(level.getBlockState(bush).getValue(TeaBushBlock.AGE) == 1, "harvest did not reset the bush");
        boolean droppedLeaves = level.getEntitiesOfClass(ItemEntity.class, new AABB(bush).inflate(2))
                .stream()
                .anyMatch(entity -> entity.getItem().is(CoffeeTeasContent.FRESH_TEA_LEAVES));
        helper.assertTrue(droppedLeaves, "harvest dropped no fresh leaves");
        helper.succeed();
    }

    public static void campfireDries(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        var recipe = level.getServer().getRecipeManager().getRecipeFor(
                RecipeType.CAMPFIRE_COOKING,
                new SingleRecipeInput(new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES)),
                level);
        helper.assertTrue(recipe.isPresent(), "no campfire recipe");
        CampfireCookingRecipe cooking = recipe.get().value();
        helper.assertTrue(cooking.cookingTime() == 600, "campfire time " + cooking.cookingTime());
        helper.assertTrue(cooking.assemble(new SingleRecipeInput(new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES))).is(CoffeeTeasContent.DRIED_TEA_LEAVES), "campfire result");
        helper.succeed();
    }

    public static void seedDrops(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(KETTLE);
        fillBiome(helper, pos, "taiga");
        helper.assertTrue(level.getBiome(pos).is(biome("taiga")), "taiga was not applied");
        int taiga = seedRolls(level, pos, ItemStack.EMPTY, 200);
        helper.assertTrue(taiga > 0 && taiga < 50, "taiga seed rolls " + taiga);
        int shears = seedRolls(level, pos, new ItemStack(Items.SHEARS), 200);
        helper.assertTrue(shears == 0, "shears still dropped seeds " + shears);
        fillBiome(helper, pos, "plains");
        helper.assertTrue(level.getBiome(pos).is(biome("plains")), "plains was not applied");
        int plains = seedRolls(level, pos, ItemStack.EMPTY, 200);
        helper.assertTrue(plains == 0, "plains dropped seeds " + plains);
        helper.succeed();
    }

    public static void tradeCompostCutout(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ResourceKey<VillagerTrade> tradeKey = ResourceKey.create(Registries.VILLAGER_TRADE, Constants.id("tea_seeds"));
        var trades = level.registryAccess().lookupOrThrow(Registries.VILLAGER_TRADE);
        VillagerTrade trade = trades.getOrThrow(tradeKey).value();
        TagKey<VillagerTrade> common = TagKey.create(Registries.VILLAGER_TRADE, Identifier.withDefaultNamespace("wandering_trader/common"));
        helper.assertTrue(trades.getOrThrow(common).stream().anyMatch(holder -> holder.is(tradeKey)), "trade missing from wanderer common");
        var offer = trade.getOffer(new net.minecraft.world.level.storage.loot.LootContext.Builder(
                new LootParams.Builder(level).create(LootContextParamSets.EMPTY)).create(java.util.Optional.empty()));
        helper.assertTrue(offer.getResult().is(CoffeeTeasContent.TEA_SEEDS), "trade does not give tea seeds");
        helper.assertTrue(offer.getBaseCostA().is(Items.EMERALD), "trade does not cost an emerald");

        helper.assertTrue(new Compostable(ContextIntProviders.COMPOSTABLE_LOW).equals(new ItemStack(CoffeeTeasContent.TEA_SEEDS).get(DataComponents.COMPOSTABLE)), "seed compost");
        helper.assertTrue(new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).equals(new ItemStack(CoffeeTeasContent.FRESH_TEA_LEAVES).get(DataComponents.COMPOSTABLE)), "fresh compost");
        helper.assertTrue(new Compostable(ContextIntProviders.COMPOSTABLE_MEDIUM).equals(new ItemStack(CoffeeTeasContent.DRIED_TEA_LEAVES).get(DataComponents.COMPOSTABLE)), "dried compost");
        helper.assertTrue(!new ItemStack(CoffeeTeasContent.MUG).has(DataComponents.COMPOSTABLE), "mug composts");

        String meta = readClasspath("/assets/killerkills_coffee_teas/textures/block/tea_bush_stage0.png.mcmeta");
        helper.assertTrue(meta.contains("strict_cutout"), "bush texture is not cutout: " + meta);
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

    private static boolean near(int actual, int expected) {
        return actual <= expected && actual >= expected - 5;
    }

    private static ResourceKey<Biome> biome(String path) {
        return ResourceKey.create(Registries.BIOME, Identifier.withDefaultNamespace(path));
    }

    private static void fillBiome(GameTestHelper helper, BlockPos pos, String path) {
        ServerLevel level = helper.getLevel();
        // Biome lookup samples a neighborhood of quart positions, so one block is not enough.
        BlockPos from = pos.offset(-8, -8, -8);
        BlockPos to = pos.offset(8, 8, 8);
        for (int x = SectionPos.blockToSectionCoord(from.getX()); x <= SectionPos.blockToSectionCoord(to.getX()); x++) {
            for (int z = SectionPos.blockToSectionCoord(from.getZ()); z <= SectionPos.blockToSectionCoord(to.getZ()); z++) {
                level.getChunk(x, z);
            }
        }
        Holder<Biome> holder = level.registryAccess().lookupOrThrow(Registries.BIOME).getOrThrow(biome(path));
        Either<Integer, CommandSyntaxException> result = FillBiomeCommand.fill(level, from, to, holder);
        helper.assertTrue(result.left().isPresent(), "could not set biome " + path);
    }

    private static int seedRolls(ServerLevel level, BlockPos pos, ItemStack tool, int trials) {
        LootTable table = level.getServer().reloadableRegistries().getLootTable(
                ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/short_grass")));
        LootParams params = new LootParams.Builder(level)
                .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                .withParameter(LootContextParams.BLOCK_STATE, Blocks.SHORT_GRASS.defaultBlockState())
                .withParameter(LootContextParams.TOOL, tool)
                .create(LootContextParamSets.BLOCK);
        int hits = 0;
        for (int i = 0; i < trials; i++) {
            if (table.getRandomItems(params, i).stream().anyMatch(stack -> stack.is(CoffeeTeasContent.TEA_SEEDS))) {
                hits++;
            }
        }
        return hits;
    }

    private static String readClasspath(String path) {
        try (var input = TeaGameTests.class.getResourceAsStream(path)) {
            if (input == null) {
                return "";
            }
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            return "";
        }
    }
}
