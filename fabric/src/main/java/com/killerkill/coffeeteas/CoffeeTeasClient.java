package com.killerkill.coffeeteas;

import com.killerkill.coffeeteas.network.ModMarkerPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.item.CreativeModeTabs;

public class CoffeeTeasClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> client.execute(() -> {
            ModPresence.set(ClientPlayNetworking.canSend(ModMarkerPayload.TYPE));
            invalidateCreativeTabs();
        }));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> client.execute(() -> {
            ModPresence.reset();
            invalidateCreativeTabs();
        }));
    }

    private static void invalidateCreativeTabs() {
        CreativeModeTabs.CACHED_PARAMETERS = null;
    }
}
