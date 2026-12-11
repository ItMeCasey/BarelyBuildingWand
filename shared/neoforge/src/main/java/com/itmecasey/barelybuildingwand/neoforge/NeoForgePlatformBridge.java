package com.itmecasey.barelybuildingwand.neoforge;

import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class NeoForgePlatformBridge implements PlatformBridge {

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        NeoForgeHooks.sendToClient(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        NeoForgeHooks.sendToServer(payload);
    }
}
