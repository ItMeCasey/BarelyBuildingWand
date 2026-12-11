package com.itmecasey.barelybuildingwand.fabric;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.client.WandHudOverlay;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class FabricHooks {

    private FabricHooks() {}

    public static void registerContent() {
        for (WandTier tier : WandTier.values()) {
            Item item = Registry.register(
                BuiltInRegistries.ITEM,
                Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, tier.id()),
                WandRegistry.createBuildingWand(tier)
            );
            WandRegistry.registerBuildingWand(tier, () -> item);
        }

        Item swapper = Registry.register(
            BuiltInRegistries.ITEM,
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, WandRegistry.SWAPPER_WAND_ID),
            WandRegistry.createSwapperWand()
        );
        WandRegistry.registerSwapperWand(() -> swapper);

        CreativeModeTab tab = Registry.register(
            BuiltInRegistries.CREATIVE_MODE_TAB,
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, WandRegistry.CREATIVE_TAB_ID),
            WandRegistry.createCreativeTab()
        );
        WandRegistry.registerCreativeTab(() -> tab);

        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.TOOLS_AND_UTILITIES).register(entries -> {
            for (WandTier tier : WandTier.values()) {
                entries.accept(WandRegistry.getBuildingWand(tier));
            }
            entries.accept(WandRegistry.getSwapperWand());
        });
    }

    public static void registerPayloads() {
        PayloadTypeRegistry.serverboundPlay().register(
            WandPayloads.CycleModePayload.TYPE,
            WandPayloads.CycleModePayload.CODEC
        );
        PayloadTypeRegistry.serverboundPlay().register(
            WandPayloads.UndoPayload.TYPE,
            WandPayloads.UndoPayload.CODEC
        );
    }

    public static void registerClientKeybinds() {
        KeyMappingHelper.registerKeyMapping(WandKeybinds.cycleModeKey());
        KeyMappingHelper.registerKeyMapping(WandKeybinds.undoKey());
    }

    public static void registerClientRender() {
        LevelRenderEvents.AFTER_TRANSLUCENT_TERRAIN.register(context ->
            VersionBootstrap.renderPreview(
                new PoseStack(),
                VersionBridge.Holder.get().getMainCamera(Minecraft.getInstance())
            ));
        HudElementRegistry.addLast(
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, "hud"),
            graphics -> WandHudOverlay.render(new WandHudOverlay.HudPainter() {
                @Override
                public void fill(int x1, int y1, int x2, int y2, int color) {
                    graphics.fill(x1, y1, x2, y2, color);
                }

                @Override
                public void drawString(net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
                    graphics.text(font, text, x, y, color, shadow);
                }
            })
        );
    }
}
