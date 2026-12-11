package com.itmecasey.barelybuildingwand.fabric;

import com.itmecasey.barelybuildingwand.core.WandConfig;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;

public final class WandFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new FabricPlatformBridge());
        WandConfig.load(FabricLoader.getInstance().getConfigDir().resolve("barelybuildingwand.json"));

        FabricHooks.registerContent();
        FabricHooks.registerPayloads();

        ServerPlayNetworking.registerGlobalReceiver(
            WandPayloads.CycleModePayload.TYPE,
            (payload, context) -> context.server().execute(() ->
                WandPayloads.handleCycleModeServer(context.player(), payload))
        );
        ServerPlayNetworking.registerGlobalReceiver(
            WandPayloads.UndoPayload.TYPE,
            (payload, context) -> context.server().execute(() ->
                WandPayloads.handleUndoServer(context.player()))
        );

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> WandUndoManager.clearAll());
    }
}
