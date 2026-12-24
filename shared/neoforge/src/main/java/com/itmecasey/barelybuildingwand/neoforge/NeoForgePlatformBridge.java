package com.itmecasey.barelybuildingwand.neoforge;

import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.state.BlockState;

public final class NeoForgePlatformBridge implements PlatformBridge {

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        NeoForgeHooks.sendToClient(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        NeoForgeHooks.sendToServer(payload);
    }

    @Override
    public boolean playBlockPlaceSound(ServerLevel level, BlockPos pos, BlockState state) {
        NeoForgeHooks.playBlockPlaceSound(level, pos, state);
        return true;
    }

    @Override
    public boolean registersKeyCategories() {
        return true;
    }
}
