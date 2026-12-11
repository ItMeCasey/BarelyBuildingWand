package com.itmecasey.barelybuildingwand.client;

import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/**
 * Client keybinds and Shift+Scroll mode cycling for Barely Building Wand.
 */
public final class WandKeybinds {

    public static final String CATEGORY = "key.categories.barelybuildingwand";

    private static KeyMapping cycleModeKey;
    private static KeyMapping undoKey;

    private WandKeybinds() {}

    public static KeyMapping cycleModeKey() {
        if (cycleModeKey == null) {
            cycleModeKey = VersionBridge.Holder.get()
                .createKeyMapping("key.barelybuildingwand.cycle_mode", InputConstants.KEY_V);
        }
        return cycleModeKey;
    }

    public static KeyMapping undoKey() {
        if (undoKey == null) {
            undoKey = VersionBridge.Holder.get()
                .createKeyMapping("key.barelybuildingwand.undo", InputConstants.KEY_U);
        }
        return undoKey;
    }

    public static void onClientTick(Minecraft mc) {
        WandPreviewComputer.update(mc);

        if (mc.player == null || VersionBridge.Holder.get().isScreenOpen(mc)) {
            return;
        }
        while (cycleModeKey().consumeClick()) {
            if (!WandPreviewComputer.findHeldWand(mc.player).isEmpty()) {
                PlatformBridge.Holder.get().sendToServer(new WandPayloads.CycleModePayload(false));
            }
        }
        while (undoKey().consumeClick()) {
            PlatformBridge.Holder.get().sendToServer(new WandPayloads.UndoPayload());
        }
    }

    /**
     * @return true if the scroll event was consumed (player is holding a wand and sneaking)
     */
    public static boolean onMouseScroll(double scrollDeltaY) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || VersionBridge.Holder.get().isScreenOpen(mc)) {
            return false;
        }
        if (!mc.player.isShiftKeyDown()) {
            return false;
        }
        if (WandPreviewComputer.findHeldWand(mc.player).isEmpty()) {
            return false;
        }
        if (scrollDeltaY != 0) {
            PlatformBridge.Holder.get().sendToServer(new WandPayloads.CycleModePayload(scrollDeltaY < 0));
            return true;
        }
        return false;
    }
}
