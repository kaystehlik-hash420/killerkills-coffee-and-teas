package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.content.CoffeeTeasContent;
import com.killerkill.coffeeteas.loot.AddItemModifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.RegisterEvent;

@Mod(Constants.MOD_ID)
public class CoffeeTeas {
    public static final CreativeModeTab TAB = CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup." + Constants.MOD_ID))
            .icon(() -> new ItemStack(CoffeeTeasContent.MUG))
            .displayItems((parameters, output) -> {
                for (var item : CoffeeTeasContent.creativeItems()) {
                    output.accept(item);
                }
            })
            .build();

    public CoffeeTeas(IEventBus bus) {
        bus.addListener(CoffeeTeas::register);
        bus.addListener(CoffeeTeasGameTests::register);
        AddItemModifier.LOOT_MODIFIERS.register(bus);
        CommonClass.init();
    }

    private static void register(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> CoffeeTeasContent.registerBlocks(helper::register));
        event.register(Registries.ITEM, helper -> CoffeeTeasContent.registerItems(helper::register));
        event.register(Registries.BLOCK_ENTITY_TYPE, helper -> helper.register(Constants.id("kettle"), CoffeeTeasContent.KETTLE_BE));
        event.register(Registries.CREATIVE_MODE_TAB, helper -> helper.register(Constants.id("main"), TAB));
    }
}
