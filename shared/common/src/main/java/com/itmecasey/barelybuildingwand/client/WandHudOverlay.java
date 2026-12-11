package com.itmecasey.barelybuildingwand.client;

import com.itmecasey.barelybuildingwand.core.LockMode;
import com.itmecasey.barelybuildingwand.core.SwapperArea;
import com.itmecasey.barelybuildingwand.core.WandConfig;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * Compact HUD overlay displayed in the top-left when the player holds a wand.
 */
public final class WandHudOverlay {

    public interface HudPainter {
        void fill(int x1, int y1, int x2, int y2, int color);
        void drawString(Font font, Component text, int x, int y, int color, boolean shadow);
    }

    private WandHudOverlay() {}

    public static void render(HudPainter painter) {
        if (!WandConfig.get().showHudOverlay) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        VersionBridge bridge = VersionBridge.Holder.get();
        if (mc.player == null || bridge.isHudHidden(mc) || bridge.isScreenOpen(mc)) {
            return;
        }
        ItemStack held = WandPreviewComputer.findHeldWand(mc.player);
        if (held.isEmpty()) {
            return;
        }

        Font font = mc.font;
        String line1;
        String line2;

        if (held.getItem() instanceof BuildingWandItem wand) {
            LockMode mode = BuildingWandItem.getLockMode(held);
            line1 = held.getHoverName().getString();
            line2 = "Mode: " + mode.displayName() + " | Max: " + wand.getTier().maxBlocks();
        } else if (held.getItem() instanceof BlockSwapperWandItem) {
            SwapperArea area = BlockSwapperWandItem.getArea(held);
            String boundId = BlockSwapperWandItem.getBoundBlockId(held);
            String boundName = "Unbound";
            if (!boundId.isEmpty()) {
                Block b = bridge.getBlockById(boundId);
                boundName = (b != null && b != Blocks.AIR) ? b.getName().getString() : boundId;
            }
            line1 = held.getHoverName().getString() + " (" + area.displayName() + ")";
            line2 = "Target: " + boundName;
        } else {
            return;
        }

        int width = Math.max(font.width(line1), font.width(line2)) + 12;
        int x = 8;
        int y = 8;
        int h = 26;

        painter.fill(x, y, x + width, y + h, 0x9010141A);
        painter.fill(x, y, x + width, y + 1, 0xCC3CE6D0);
        painter.drawString(font, Component.literal(line1), x + 6, y + 4, 0xFFEAF6F6, true);
        painter.drawString(font, Component.literal(line2), x + 6, y + 14, 0xFFAAD8D3, true);
    }
}
