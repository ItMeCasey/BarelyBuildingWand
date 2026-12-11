package com.itmecasey.barelybuildingwand.world;

import com.itmecasey.barelybuildingwand.core.UndoHistory;
import com.itmecasey.barelybuildingwand.inventory.WandInventoryHelper;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages server-side undo history and executes safe undo actions.
 */
public final class WandUndoManager {

    private static final UndoHistory HISTORY = new UndoHistory();

    private WandUndoManager() {}

    public static UndoHistory history() {
        return HISTORY;
    }

    public static void clearAll() {
        HISTORY.clearAll();
    }

    public static void performUndo(ServerPlayer player) {
        UndoHistory.UndoAction action = HISTORY.pop(player.getUUID());
        if (action == null) {
            VersionBridge.Holder.get().sendActionBar(player,
                Component.translatable("message.barelybuildingwand.undo_empty"));
            return;
        }

        ServerLevel level = (ServerLevel) player.level();
        VersionBridge bridge = VersionBridge.Holder.get();
        String currentDim = bridge.getDimensionId(level);

        int reverted = 0;
        Map<Block, Integer> refundCounts = new HashMap<>();
        Map<Block, Integer> takeCounts = new HashMap<>();

        for (UndoHistory.UndoEntry entry : action.entries()) {
            if (!currentDim.equals(entry.dimensionId())) {
                continue;
            }
            BlockPos pos = new BlockPos(entry.x(), entry.y(), entry.z());
            if (!level.isLoaded(pos)) {
                continue;
            }
            BlockState current = level.getBlockState(pos);
            String currentId = bridge.getBlockId(current.getBlock());
            if (!currentId.equals(entry.placedBlockId())) {
                continue;
            }

            Block prevBlock = bridge.getBlockById(entry.previousBlockId());
            if (prevBlock == null) {
                prevBlock = Blocks.AIR;
            }
            Block placedBlock = bridge.getBlockById(entry.placedBlockId());

            if (!player.isCreative()) {
                if (prevBlock != Blocks.AIR && prevBlock.asItem() != Items.AIR) {
                    int available = WandInventoryHelper.countAvailable(player, prevBlock.asItem());
                    int alreadyNeeded = takeCounts.getOrDefault(prevBlock, 0);
                    if (available <= alreadyNeeded) {
                        continue;
                    }
                    takeCounts.put(prevBlock, alreadyNeeded + 1);
                }
                if (placedBlock != null && placedBlock != Blocks.AIR && placedBlock.asItem() != Items.AIR) {
                    refundCounts.merge(placedBlock, 1, Integer::sum);
                }
            }

            level.setBlock(pos, prevBlock.defaultBlockState(), Block.UPDATE_ALL);
            reverted++;
        }

        if (!player.isCreative()) {
            for (Map.Entry<Block, Integer> e : takeCounts.entrySet()) {
                WandInventoryHelper.consume(player, e.getKey().asItem(), e.getValue());
            }
            for (Map.Entry<Block, Integer> e : refundCounts.entrySet()) {
                WandInventoryHelper.giveOrDropSingle(player, e.getKey().asItem(), e.getValue());
            }
        }

        if (reverted > 0) {
            level.playSound(null, player.blockPosition(), SoundEvents.ENDERMAN_TELEPORT, SoundSource.PLAYERS, 0.35f, 1.4f);
            bridge.sendActionBar(player, Component.translatable("message.barelybuildingwand.undo_success", reverted));
        } else {
            bridge.sendActionBar(player, Component.translatable("message.barelybuildingwand.undo_nothing"));
        }
    }
}
