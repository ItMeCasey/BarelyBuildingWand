package com.itmecasey.barelybuildingwand.fabric;

import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;

public final class WandFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        FabricHooks.registerClientKeybinds();
        ClientTickEvents.END_CLIENT_TICK.register(WandKeybinds::onClientTick);
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> PreviewBoxTracker.clear());
        FabricHooks.registerClientRender();
    }
}
