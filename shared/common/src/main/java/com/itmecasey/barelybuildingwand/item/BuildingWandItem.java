package com.itmecasey.barelybuildingwand.item;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.FaceAxis;
import com.itmecasey.barelybuildingwand.core.GridPos;
import com.itmecasey.barelybuildingwand.core.LockMode;
import com.itmecasey.barelybuildingwand.core.UndoHistory;
import com.itmecasey.barelybuildingwand.core.WandPlanner;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.inventory.WandInventoryHelper;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Building Wand item that extends matching adjacent blocks on the targeted face.
 */
public class BuildingWandItem extends Item {

    private final WandTier tier;

    public BuildingWandItem(WandTier tier, Properties properties) {
        super(properties);
        this.tier = tier;
    }

    public WandTier getTier() {
        return tier;
    }

    public static LockMode getLockMode(ItemStack stack) {
        String id = VersionBridge.Holder.get()
            .getCustomTagString(stack, WandConstants.TAG_LOCK_MODE, LockMode.NO_LOCK.id());
        return LockMode.fromId(id);
    }

    public static void setLockMode(ItemStack stack, LockMode mode) {
        VersionBridge.Holder.get().setCustomTagString(stack, WandConstants.TAG_LOCK_MODE, mode.id());
    }

    public static FaceAxis toFaceAxis(Direction dir) {
        return switch (dir) {
            case DOWN -> FaceAxis.DOWN;
            case UP -> FaceAxis.UP;
            case NORTH -> FaceAxis.NORTH;
            case SOUTH -> FaceAxis.SOUTH;
            case WEST -> FaceAxis.WEST;
            case EAST -> FaceAxis.EAST;
        };
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (player == null) {
            return InteractionResult.PASS;
        }

        BlockPos clickedPos = context.getClickedPos();
        BlockState targetState = level.getBlockState(clickedPos);
        if (targetState.isAir() || targetState.getBlock().asItem() == Items.AIR) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        ServerPlayer serverPlayer = (ServerPlayer) player;
        ItemStack wandStack = context.getItemInHand();

        Block targetBlock = targetState.getBlock();
        int available = serverPlayer.isCreative()
            ? Integer.MAX_VALUE
            : WandInventoryHelper.countAvailable(serverPlayer, targetBlock.asItem());
        if (available <= 0) {
            VersionBridge.Holder.get().sendActionBar(serverPlayer,
                Component.translatable("message.barelybuildingwand.no_blocks", targetBlock.getName()));
            return InteractionResult.FAIL;
        }

        int remainingDurability = serverPlayer.isCreative()
            ? Integer.MAX_VALUE
            : Math.max(0, wandStack.getMaxDamage() - wandStack.getDamageValue());
        int maxCount = Math.min(tier.maxBlocks(), Math.min(available, remainingDurability));
        if (maxCount <= 0) {
            return InteractionResult.FAIL;
        }

        LockMode mode = getLockMode(wandStack);
        FaceAxis face = toFaceAxis(context.getClickedFace());
        GridPos origin = new GridPos(clickedPos.getX(), clickedPos.getY(), clickedPos.getZ());

        List<GridPos> planned = WandPlanner.planBuild(
            origin,
            face,
            mode,
            maxCount,
            gp -> {
                BlockPos bp = new BlockPos(gp.x(), gp.y(), gp.z());
                return serverLevel.isLoaded(bp) && serverLevel.getBlockState(bp).getBlock() == targetBlock;
            },
            gp -> {
                BlockPos bp = new BlockPos(gp.x(), gp.y(), gp.z());
                return serverLevel.isInWorldBounds(bp)
                    && serverLevel.isLoaded(bp)
                    && canPlaceInto(serverLevel, bp)
                    && serverLevel.isUnobstructed(targetState, bp, net.minecraft.world.phys.shapes.CollisionContext.of(serverPlayer));
            }
        );

        if (planned.isEmpty()) {
            return InteractionResult.PASS;
        }

        BlockState placeState = targetState;
        if (placeState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            placeState = placeState.setValue(BlockStateProperties.WATERLOGGED, false);
        }

        VersionBridge bridge = VersionBridge.Holder.get();
        String dimId = bridge.getDimensionId(serverLevel);
        String placedId = bridge.getBlockId(placeState.getBlock());
        List<UndoHistory.UndoEntry> undoEntries = new ArrayList<>(planned.size());

        int placedCount = 0;
        for (GridPos gp : planned) {
            BlockPos bp = new BlockPos(gp.x(), gp.y(), gp.z());
            BlockState oldState = serverLevel.getBlockState(bp);
            String oldId = bridge.getBlockId(oldState.getBlock());
            if (serverLevel.setBlock(bp, placeState, Block.UPDATE_ALL)) {
                undoEntries.add(new UndoHistory.UndoEntry(dimId, bp.getX(), bp.getY(), bp.getZ(), oldId, placedId));
                placedCount++;
            }
        }

        if (placedCount > 0) {
            if (!serverPlayer.isCreative()) {
                WandInventoryHelper.consume(serverPlayer, targetBlock.asItem(), placedCount);
                bridge.hurtAndBreak(wandStack, placedCount, serverLevel, serverPlayer);
            }
            WandUndoManager.history().push(serverPlayer.getUUID(), new UndoHistory.UndoAction(undoEntries, false));

            SoundType soundType = placeState.getSoundType();
            serverLevel.playSound(null, clickedPos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0f) / 2.0f, soundType.getPitch() * 0.8f);
        }

        return InteractionResult.SUCCESS;
    }

    public static boolean canPlaceInto(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        return state.isAir() || state.canBeReplaced();
    }

    public void addWandTooltip(ItemStack stack, Consumer<Component> tooltipAdder) {
        LockMode mode = getLockMode(stack);
        tooltipAdder.accept(Component.translatable("tooltip.barelybuildingwand.max_blocks", tier.maxBlocks())
            .withStyle(ChatFormatting.GRAY));
        tooltipAdder.accept(Component.translatable("tooltip.barelybuildingwand.lock_mode", mode.displayName())
            .withStyle(ChatFormatting.AQUA));
    }
}
