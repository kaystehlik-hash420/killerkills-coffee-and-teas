package com.killerkill.coffeeteas.content;

import com.killerkill.coffeeteas.Constants;
import com.killerkill.coffeeteas.block.KettleBlock;
import com.killerkill.coffeeteas.block.TeaBushBlock;
import com.killerkill.coffeeteas.block.entity.KettleBlockEntity;
import com.killerkill.coffeeteas.item.TeaItem;
import com.killerkill.coffeeteas.tea.TeaKind;
import java.util.function.BiConsumer;
import net.minecraft.resources.Identifier;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;

public final class CoffeeTeasContent {
    public static final TeaBushBlock TEA_BUSH = new TeaBushBlock(block("tea_bush")
            .mapColor(MapColor.PLANT)
            .noCollision()
            .instabreak()
            .sound(SoundType.SWEET_BERRY_BUSH)
            .pushReaction(PushReaction.POPPED)
            .randomTicks());
    public static final KettleBlock KETTLE = new KettleBlock(block("kettle")
            .mapColor(MapColor.METAL)
            .strength(2.0F)
            .sound(SoundType.METAL)
            .noOcclusion());
    public static final BlockEntityType<KettleBlockEntity> KETTLE_BE =
            new BlockEntityType<>(KettleBlockEntity::new, Set.of(KETTLE));

    public static final Item TEA_SEEDS = new BlockItem(TEA_BUSH, item("tea_seeds").compostable(ContextIntProviders.COMPOSTABLE_LOW));
    public static final Item FRESH_TEA_LEAVES = new Item(item("fresh_tea_leaves").compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
    public static final Item DRIED_TEA_LEAVES = new Item(item("dried_tea_leaves").compostable(ContextIntProviders.COMPOSTABLE_MEDIUM));
    public static final Item MUG = new Item(item("mug").stacksTo(64));
    public static final Item KETTLE_ITEM = new BlockItem(KETTLE, item("kettle"));
    public static final Item GREEN_TEA = new TeaItem(TeaKind.GREEN, item("green_tea"));
    public static final Item BLACK_TEA = new TeaItem(TeaKind.BLACK, item("black_tea"));
    public static final Item GLOW_TEA = new TeaItem(TeaKind.GLOW, item("glow_tea"));
    public static final Item CALM_TEA = new TeaItem(TeaKind.CALM, item("calm_tea"));

    public static List<Item> creativeItems() {
        return List.of(TEA_SEEDS, FRESH_TEA_LEAVES, DRIED_TEA_LEAVES, MUG, KETTLE_ITEM, GREEN_TEA, BLACK_TEA, GLOW_TEA, CALM_TEA);
    }

    private CoffeeTeasContent() {}

    private static BlockBehaviour.Properties block(String name) {
        return BlockBehaviour.Properties.of().setId(ResourceKey.create(Registries.BLOCK, Constants.id(name)));
    }

    private static Item.Properties item(String name) {
        return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, Constants.id(name)));
    }

    public static void registerBlocks(BiConsumer<Identifier, Block> register) {
        register.accept(Constants.id("tea_bush"), TEA_BUSH);
        register.accept(Constants.id("kettle"), KETTLE);
    }

    public static void registerItems(BiConsumer<Identifier, Item> register) {
        register.accept(Constants.id("tea_seeds"), TEA_SEEDS);
        register.accept(Constants.id("fresh_tea_leaves"), FRESH_TEA_LEAVES);
        register.accept(Constants.id("dried_tea_leaves"), DRIED_TEA_LEAVES);
        register.accept(Constants.id("mug"), MUG);
        register.accept(Constants.id("kettle"), KETTLE_ITEM);
        register.accept(Constants.id("green_tea"), GREEN_TEA);
        register.accept(Constants.id("black_tea"), BLACK_TEA);
        register.accept(Constants.id("glow_tea"), GLOW_TEA);
        register.accept(Constants.id("calm_tea"), CALM_TEA);
    }

}
