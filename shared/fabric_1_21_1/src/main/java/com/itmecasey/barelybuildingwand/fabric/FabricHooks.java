package com.itmecasey.barelybuildingwand.fabric;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.client.WandHudOverlay;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class FabricHooks {

    private FabricHooks() {}

    public static void registerContent() {
        for (WandTier tier : WandTier.values()) {
            Item item = Registry.register(
                BuiltInRegistries.ITEM,
                ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, tier.id()),
                WandRegistry.createBuildingWand(tier)
            );
            WandRegistry.registerBuildingWand(tier, () -> item);
        }

        Item swapper = Registry.register(
            BuiltInRegistries.ITEM,
            ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, WandRegistry.SWAPPER_WAND_ID),
            WandRegistry.createSwapperWand()
        );
        WandRegistry.registerSwapperWand(() -> swapper);

        CreativeModeTab tab = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, WandRegistry.CREATIVE_TAB_ID),
            WandRegistry.createCreativeTab()
        );
        WandRegistry.registerCreativeTab(() -> tab);

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            for (WandTier tier : WandTier.values()) {
                entries.accept(WandRegistry.getBuildingWand(tier));
            }
            entries.accept(WandRegistry.getSwapperWand());
        });
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.playC2S().register(
            WandPayloads.CycleModePayload.TYPE,
            WandPayloads.CycleModePayload.CODEC
        );
        PayloadTypeRegistry.playC2S().register(
            WandPayloads.UndoPayload.TYPE,
            WandPayloads.UndoPayload.CODEC
        );
    }

    public static void registerClientKeybinds() {
        KeyBindingHelper.registerKeyBinding(WandKeybinds.cycleModeKey());
        KeyBindingHelper.registerKeyBinding(WandKeybinds.undoKey());
    }

    public static void registerClientRender() {
        WorldRenderEvents.AFTER_TRANSLUCENT.register(context ->
            VersionBootstrap.renderPreview(context.matrixStack(), context.camera()));
        HudRenderCallback.EVENT.register((graphics, tickCounter) ->
            WandHudOverlay.render(new WandHudOverlay.HudPainter() {
                @Override
                public void fill(int x1, int y1, int x2, int y2, int color) {
                    graphics.fill(x1, y1, x2, y2, color);
                }

                @Override
                public void drawString(net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
                    graphics.drawString(font, text, x, y, color, shadow);
                }
            }));
    }
}
