package com.itmecasey.barelybuildingwand.item;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.FaceAxis;
import com.itmecasey.barelybuildingwand.core.GridPos;
import com.itmecasey.barelybuildingwand.core.SwapperArea;
import com.itmecasey.barelybuildingwand.core.UndoHistory;
import com.itmecasey.barelybuildingwand.core.WandPlanner;
import com.itmecasey.barelybuildingwand.inventory.WandInventoryHelper;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Block Swapper Wand: Shift+Right-Click to bind a replacement block, Right-Click to swap a face area.
 */
public class BlockSwapperWandItem extends Item {

    public BlockSwapperWandItem(Properties properties) {
        super(properties);
    }

    public static SwapperArea getArea(ItemStack stack) {
        int radius = VersionBridge.Holder.get()
            .getCustomTagInt(stack, WandConstants.TAG_SWAPPER_AREA, SwapperArea.AREA_3X3.radius());
        return SwapperArea.fromRadius(radius);
    }

    public static void setArea(ItemStack stack, SwapperArea area) {
        VersionBridge.Holder.get().setCustomTagInt(stack, WandConstants.TAG_SWAPPER_AREA, area.radius());
    }

    public static String getBoundBlockId(ItemStack stack) {
        return VersionBridge.Holder.get().getCustomTagString(stack, WandConstants.TAG_BOUND_BLOCK, "");
    }

    public static void setBoundBlockId(ItemStack stack, String blockId) {
        VersionBridge.Holder.get().setCustomTagString(stack, WandConstants.TAG_BOUND_BLOCK, blockId);
    }

    public static boolean isSwappable(Level level, BlockPos pos, Block replacementBlock) {
        if (!level.isInWorldBounds(pos) || !level.isLoaded(pos)) {
            return false;
        }
        BlockState state = level.getBlockState(pos);
        if (state.isAir()) {
            return false;
        }
        if (state.getDestroySpeed(level, pos) < 0.0f) {
            return false;
        }
        if (level.getBlockEntity(pos) != null) {
            return false;
        }
        return state.getBlock() != replacementBlock;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockPos clickedPos = context.getClickedPos();
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.isAir()) {
            return InteractionResult.PASS;
        }

        ItemStack wandStack = context.getItemInHand();

        if (player.isShiftKeyDown()) {
            if (clickedState.getBlock().asItem() == Items.AIR || level.getBlockEntity(clickedPos) != null) {
                if (!level.isClientSide()) {
                    VersionBridge.Holder.get().sendActionBar(player,
                        Component.translatable("message.barelybuildingwand.cannot_bind"));
                }
                return InteractionResult.FAIL;
            }
            if (!level.isClientSide()) {
                VersionBridge bridge = VersionBridge.Holder.get();
                setBoundBlockId(wandStack, bridge.getBlockId(clickedState.getBlock()));
                level.playSound(null, clickedPos, SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 0.7f, 1.3f);
                bridge.sendActionBar(player,
                    Component.translatable("message.barelybuildingwand.bound_block", clickedState.getBlock().getName()));
            }
            return InteractionResult.SUCCESS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ServerPlayer serverPlayer = (ServerPlayer) player;
        VersionBridge bridge = VersionBridge.Holder.get();

        String boundId = getBoundBlockId(wandStack);
        Block replacement = boundId.isEmpty() ? null : bridge.getBlockById(boundId);
        if (replacement == null || replacement == Blocks.AIR || replacement.asItem() == Items.AIR) {
            bridge.sendActionBar(serverPlayer, Component.translatable("message.barelybuildingwand.not_bound"));
            return InteractionResult.FAIL;
        }

        int available = serverPlayer.isCreative()
            ? Integer.MAX_VALUE
            : WandInventoryHelper.countAvailable(serverPlayer, replacement.asItem());
        if (available <= 0) {
            bridge.sendActionBar(serverPlayer,
                Component.translatable("message.barelybuildingwand.no_blocks", replacement.getName()));
            return InteractionResult.FAIL;
        }

        int remainingDurability = serverPlayer.isCreative()
            ? Integer.MAX_VALUE
            : Math.max(0, wandStack.getMaxDamage() - wandStack.getDamageValue());
        int cap = Math.min(available, remainingDurability);
        if (cap <= 0) {
            return InteractionResult.FAIL;
        }

        SwapperArea area = getArea(wandStack);
        FaceAxis face = BuildingWandItem.toFaceAxis(context.getClickedFace());
        GridPos origin = new GridPos(clickedPos.getX(), clickedPos.getY(), clickedPos.getZ());

        List<GridPos> planned = WandPlanner.planSwap(
            origin,
            face,
            area,
            gp -> isSwappable(serverLevel, new BlockPos(gp.x(), gp.y(), gp.z()), replacement)
        );

        if (planned.isEmpty()) {
            return InteractionResult.PASS;
        }

        BlockState replacementState = replacement.defaultBlockState();
        String dimId = bridge.getDimensionId(serverLevel);
        String placedId = bridge.getBlockId(replacement);

        List<UndoHistory.UndoEntry> undoEntries = new ArrayList<>();
        List<ItemStack> drops = new ArrayList<>();
        int swapped = 0;

        for (GridPos gp : planned) {
            if (swapped >= cap) {
                break;
            }
            BlockPos bp = new BlockPos(gp.x(), gp.y(), gp.z());
            BlockState oldState = serverLevel.getBlockState(bp);
            if (!isSwappable(serverLevel, bp, replacement)) {
                continue;
            }

            String oldId = bridge.getBlockId(oldState.getBlock());
            List<ItemStack> blockDrops = Block.getDrops(oldState, serverLevel, bp, null, serverPlayer, ItemStack.EMPTY);
            if (serverLevel.setBlock(bp, replacementState, Block.UPDATE_ALL)) {
                drops.addAll(blockDrops);
                undoEntries.add(new UndoHistory.UndoEntry(dimId, bp.getX(), bp.getY(), bp.getZ(), oldId, placedId));
                swapped++;
            }
        }

        if (swapped > 0) {
            if (!serverPlayer.isCreative()) {
                WandInventoryHelper.consume(serverPlayer, replacement.asItem(), swapped);
                WandInventoryHelper.giveOrDrop(serverPlayer, drops);
                bridge.hurtAndBreak(wandStack, swapped, serverLevel, serverPlayer);
            }
            WandUndoManager.history().push(serverPlayer.getUUID(), new UndoHistory.UndoAction(undoEntries, true));

            SoundType soundType = replacementState.getSoundType();
            serverLevel.playSound(null, clickedPos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0f) / 2.0f, soundType.getPitch() * 0.9f);
        }

        return InteractionResult.SUCCESS;
    }

    public void addWandTooltip(ItemStack stack, Consumer<Component> tooltipAdder) {
        SwapperArea area = getArea(stack);
        String boundId = getBoundBlockId(stack);
        tooltipAdder.accept(Component.translatable("tooltip.barelybuildingwand.swapper_area", area.displayName())
            .withStyle(ChatFormatting.GOLD));
        if (boundId.isEmpty()) {
            tooltipAdder.accept(Component.translatable("tooltip.barelybuildingwand.bound_none")
                .withStyle(ChatFormatting.DARK_GRAY));
        } else {
            Block b = VersionBridge.Holder.get().getBlockById(boundId);
            Component name = (b != null && b != Blocks.AIR) ? b.getName() : Component.literal(boundId);
            tooltipAdder.accept(Component.translatable("tooltip.barelybuildingwand.bound_block", name)
                .withStyle(ChatFormatting.GREEN));
        }
    }
}
