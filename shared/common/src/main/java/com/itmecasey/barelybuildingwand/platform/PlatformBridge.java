package com.itmecasey.barelybuildingwand.platform;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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

    /** Plays the sound of a placed block where the loader has its own lookup for it; false where Minecraft's is used. */
    default boolean playBlockPlaceSound(ServerLevel level, BlockPos pos, BlockState state) {
        return false;
    }

    /** Whether the loader registers key categories itself, instead of Minecraft's own call. */
    default boolean registersKeyCategories() {
        return false;
    }
}
