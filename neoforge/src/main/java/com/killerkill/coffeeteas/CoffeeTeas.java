package com.killerkill.coffeeteas;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(Constants.MOD_ID)
public class CoffeeTeas {
    public CoffeeTeas(IEventBus eventBus) {
        CommonClass.init();
    }
}
