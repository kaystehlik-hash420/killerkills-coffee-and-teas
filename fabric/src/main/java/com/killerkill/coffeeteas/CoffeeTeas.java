package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.network.ModMarkerPayload;
import com.killerkill.coffeeteas.tea.TeaSeeds;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.fabricmc.fabric.api.loot.v3.LootTableEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.LocationPredicate;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.predicates.InvertedLootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LocationCheck;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.predicates.MatchTool;

public class CoffeeTeas implements ModInitializer {
    public static final CreativeModeTab TAB = FabricCreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + Constants.MOD_ID))
            .icon(() -> new ItemStack(CoffeeTeasContent.MUG))
            .displayItems((parameters, output) -> {
                if (!ModPresence.present()) {
                    return;
                }
                for (var item : CoffeeTeasContent.creativeItems()) {
                    output.accept(item);
                }
            })
            .build();

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.serverboundPlay().register(ModMarkerPayload.TYPE, ModMarkerPayload.CODEC);
        ServerPlayNetworking.registerGlobalReceiver(ModMarkerPayload.TYPE, (payload, context) -> {});
        CoffeeTeasContent.registerBlocks((id, block) -> Registry.register(BuiltInRegistries.BLOCK, id, block));
        CoffeeTeasContent.registerItems((id, item) -> Registry.register(BuiltInRegistries.ITEM, id, item));
        Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Constants.id("kettle"), CoffeeTeasContent.KETTLE_BE);
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, Constants.id("main"), TAB);
        LootTableEvents.MODIFY.register((key, table, source, registries) -> {
            ResourceKey<LootTable> grass = ResourceKey.create(Registries.LOOT_TABLE, Identifier.withDefaultNamespace("blocks/short_grass"));
            if (!grass.equals(key)) {
                return;
            }
            HolderSet<Biome> biomes = registries.lookupOrThrow(Registries.BIOME).getOrThrow(TeaSeeds.BIOMES);
            table.withPool(LootPool.lootPool().add(LootItem.lootTableItem(CoffeeTeasContent.TEA_SEEDS)
                    .when(LootItemRandomChanceCondition.randomChance(TeaSeeds.DROP_CHANCE))
                    .when(LocationCheck.checkLocation(LocationPredicate.Builder.location().setBiomes(biomes)))
                    .when(InvertedLootItemCondition.invert(MatchTool.toolMatches(
                            ItemPredicate.Builder.item().of(registries.lookupOrThrow(Registries.ITEM), Items.SHEARS))))));
        });
        CommonClass.init();
    }
}
