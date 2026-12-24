package com.itmecasey.barelybuildingwand.forge;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.WandHudOverlay;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

/**
 * Client-only registration. Forge reflects over every method of ForgeHooks on a dedicated server,
 * including lambda bodies, so no client type may appear in that class.
 */
public final class ForgeClientHooks {
    private ForgeClientHooks() {}

    static void register(FMLJavaModLoadingContext context) {
        RegisterKeyMappingsEvent.BUS.addListener(e -> {
            e.register(WandKeybinds.cycleModeKey());
            e.register(WandKeybinds.undoKey());
        });
        AddGuiOverlayLayersEvent.BUS.addListener(e -> e.getLayeredDraw().add(
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, "hud"),
            (graphics, delta) -> WandHudOverlay.render(new WandHudOverlay.HudPainter() {
                @Override
                public void fill(int x1, int y1, int x2, int y2, int color) {
                    graphics.fill(x1, y1, x2, y2, color);
                }

                @Override
                public void drawString(net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
                    graphics.text(font, text, x, y, color, shadow);
                }
            })
        ));
    }

    @Mod.EventBusSubscriber(modid = WandConstants.MOD_ID, value = Dist.CLIENT)
    public static final class ClientEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
            WandKeybinds.onClientTick(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static boolean onMouseScroll(InputEvent.MouseScrollingEvent event) {
            return WandKeybinds.onMouseScroll(event.getDeltaY());
        }

        // One of these two fires every frame. Setting a custom renderer here would replace the game's own block outline.
        @SubscribeEvent
        public static boolean onRenderHighlight(RenderHighlightEvent.Block event) {
            VersionBootstrap.renderPreview(new PoseStack(), event.getCamera());
            return false;
        }

        @SubscribeEvent
        public static boolean onRenderHighlight(RenderHighlightEvent.Entity event) {
            VersionBootstrap.renderPreview(new PoseStack(), event.getCamera());
            return false;
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            PreviewBoxTracker.clear();
        }
    }
}
