package com.itmecasey.barelybuildingwand.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Isolates Fabric, Forge, and NeoForge loader differences.
 */
public interface PlatformBridge {

    final class Holder {
        private static PlatformBridge instance;

        private Holder() {}

        public static void set(PlatformBridge bridge) {
            instance = bridge;
        }

        public static PlatformBridge get() {
            if (instance == null) {
                throw new IllegalStateException("PlatformBridge not initialized!");
            }
            return instance;
        }
    }

    void sendToClient(ServerPlayer player, CustomPacketPayload payload);

    void sendToServer(CustomPacketPayload payload);

    /** The sounds of a placed block; NeoForge also asks where it is. */
    @SuppressWarnings("deprecation") // deprecated on NeoForge only, which has its own
    default SoundType soundType(BlockState state, ServerLevel level, BlockPos pos) {
        return state.getSoundType();
    }
}
