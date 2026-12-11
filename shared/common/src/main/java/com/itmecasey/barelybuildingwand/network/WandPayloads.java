package com.itmecasey.barelybuildingwand.network;

import com.itmecasey.barelybuildingwand.core.LockMode;
import com.itmecasey.barelybuildingwand.core.SwapperArea;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/**
 * Network payloads for cycling wand modes and triggering undo.
 */
public final class WandPayloads {

    private WandPayloads() {}

    public record CycleModePayload(boolean reverse) implements CustomPacketPayload {
        public static final Type<CycleModePayload> TYPE =
            VersionBridge.Holder.get().createPayloadType("cycle_mode");
        public static final StreamCodec<FriendlyByteBuf, CycleModePayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, CycleModePayload::reverse, CycleModePayload::new);

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public record UndoPayload() implements CustomPacketPayload {
        public static final Type<UndoPayload> TYPE =
            VersionBridge.Holder.get().createPayloadType("undo");
        public static final StreamCodec<FriendlyByteBuf, UndoPayload> CODEC =
            StreamCodec.unit(new UndoPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    public static void handleCycleModeServer(ServerPlayer player, CycleModePayload payload) {
        ItemStack stack = player.getMainHandItem();
        if (!(stack.getItem() instanceof BuildingWandItem) && !(stack.getItem() instanceof BlockSwapperWandItem)) {
            stack = player.getOffhandItem();
            if (!(stack.getItem() instanceof BuildingWandItem) && !(stack.getItem() instanceof BlockSwapperWandItem)) {
                return;
            }
        }

        if (stack.getItem() instanceof BuildingWandItem) {
            LockMode current = BuildingWandItem.getLockMode(stack);
            LockMode next = payload.reverse() ? prevLockMode(current) : current.next();
            BuildingWandItem.setLockMode(stack, next);
            VersionBridge.Holder.get().sendActionBar(player,
                Component.translatable("message.barelybuildingwand.mode_changed", next.displayName()));
            player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.4f, 1.2f);
        } else if (stack.getItem() instanceof BlockSwapperWandItem) {
            SwapperArea current = BlockSwapperWandItem.getArea(stack);
            SwapperArea next = payload.reverse() ? prevSwapperArea(current) : current.next();
            BlockSwapperWandItem.setArea(stack, next);
            VersionBridge.Holder.get().sendActionBar(player,
                Component.translatable("message.barelybuildingwand.area_changed", next.displayName()));
            player.level().playSound(null, player.blockPosition(), SoundEvents.UI_BUTTON_CLICK.value(),
                SoundSource.PLAYERS, 0.4f, 1.3f);
        }
        player.getInventory().setChanged();
    }

    public static void handleUndoServer(ServerPlayer player) {
        WandUndoManager.performUndo(player);
    }

    private static LockMode prevLockMode(LockMode current) {
        LockMode[] vals = LockMode.values();
        return vals[(current.ordinal() - 1 + vals.length) % vals.length];
    }

    private static SwapperArea prevSwapperArea(SwapperArea current) {
        SwapperArea[] vals = SwapperArea.values();
        return vals[(current.ordinal() - 1 + vals.length) % vals.length];
    }
}
