package com.itmecasey.barelybuildingwand.client;

import com.itmecasey.barelybuildingwand.core.FaceAxis;
import com.itmecasey.barelybuildingwand.core.GridPos;
import com.itmecasey.barelybuildingwand.core.LockMode;
import com.itmecasey.barelybuildingwand.core.SwapperArea;
import com.itmecasey.barelybuildingwand.core.WandPlanner;
import com.itmecasey.barelybuildingwand.inventory.WandInventoryHelper;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.ArrayList;
import java.util.List;

/**
 * Computes wireframe ghost block previews for whichever wand the player is holding.
 */
public final class WandPreviewComputer {

    private static final int BUILD_COLOR = 0x3CE6D0;
    private static final int SWAP_COLOR = 0xF5B942;

    private WandPreviewComputer() {}

    public static void update(Minecraft mc) {
        Player player = mc.player;
        Level level = mc.level;
        if (player == null || level == null || VersionBridge.Holder.get().isScreenOpen(mc)) {
            PreviewBoxTracker.clear();
            return;
        }

        ItemStack held = findHeldWand(player);
        if (held.isEmpty()) {
            PreviewBoxTracker.clear();
            return;
        }

        HitResult hit = mc.hitResult;
        if (!(hit instanceof BlockHitResult bhr) || hit.getType() != HitResult.Type.BLOCK) {
            PreviewBoxTracker.clear();
            return;
        }

        BlockPos clickedPos = bhr.getBlockPos();
        BlockState clickedState = level.getBlockState(clickedPos);
        if (clickedState.isAir()) {
            PreviewBoxTracker.clear();
            return;
        }

        FaceAxis face = BuildingWandItem.toFaceAxis(bhr.getDirection());
        GridPos origin = new GridPos(clickedPos.getX(), clickedPos.getY(), clickedPos.getZ());

        if (held.getItem() instanceof BuildingWandItem wand) {
            Block targetBlock = clickedState.getBlock();
            if (targetBlock.asItem() == Items.AIR) {
                PreviewBoxTracker.clear();
                return;
            }
            int available = player.isCreative()
                ? Integer.MAX_VALUE
                : WandInventoryHelper.countAvailable(player, targetBlock.asItem());
            int cap = Math.min(wand.getTier().maxBlocks(), Math.max(0, available));
            if (cap <= 0) {
                PreviewBoxTracker.clear();
                return;
            }

            LockMode mode = BuildingWandItem.getLockMode(held);
            List<GridPos> planned = WandPlanner.planBuild(
                origin,
                face,
                mode,
                cap,
                gp -> level.getBlockState(new BlockPos(gp.x(), gp.y(), gp.z())).getBlock() == targetBlock,
                gp -> {
                    BlockPos bp = new BlockPos(gp.x(), gp.y(), gp.z());
                    return level.isInWorldBounds(bp) && BuildingWandItem.canPlaceInto(level, bp);
                }
            );
            List<PreviewBoxTracker.PreviewBox> boxes = new ArrayList<>(planned.size());
            for (GridPos gp : planned) {
                boxes.add(new PreviewBoxTracker.PreviewBox(gp.x(), gp.y(), gp.z(), BUILD_COLOR));
            }
            PreviewBoxTracker.setBoxes(boxes);
        } else if (held.getItem() instanceof BlockSwapperWandItem) {
            String boundId = BlockSwapperWandItem.getBoundBlockId(held);
            Block replacement = boundId.isEmpty() ? null : VersionBridge.Holder.get().getBlockById(boundId);
            if (replacement == null || replacement == Blocks.AIR) {
                PreviewBoxTracker.clear();
                return;
            }
            int available = player.isCreative()
                ? Integer.MAX_VALUE
                : WandInventoryHelper.countAvailable(player, replacement.asItem());
            if (available <= 0) {
                PreviewBoxTracker.clear();
                return;
            }

            SwapperArea area = BlockSwapperWandItem.getArea(held);
            List<GridPos> planned = WandPlanner.planSwap(
                origin,
                face,
                area,
                gp -> BlockSwapperWandItem.isSwappable(level, new BlockPos(gp.x(), gp.y(), gp.z()), replacement)
            );
            int limit = Math.min(planned.size(), available);
            List<PreviewBoxTracker.PreviewBox> boxes = new ArrayList<>(limit);
            for (int i = 0; i < limit; i++) {
                GridPos gp = planned.get(i);
                boxes.add(new PreviewBoxTracker.PreviewBox(gp.x(), gp.y(), gp.z(), SWAP_COLOR));
            }
            PreviewBoxTracker.setBoxes(boxes);
        }
    }

    public static ItemStack findHeldWand(Player player) {
        ItemStack main = player.getMainHandItem();
        if (isWand(main)) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (isWand(off)) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    public static boolean isWand(ItemStack stack) {
        return !stack.isEmpty()
            && (stack.getItem() instanceof BuildingWandItem || stack.getItem() instanceof BlockSwapperWandItem);
    }
}
