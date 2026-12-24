package com.itmecasey.barelybuildingwand.neoforge;

import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.WandHudOverlay;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderHudEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;

public final class NeoForgeHooks {

    private NeoForgeHooks() {}

    public static boolean isClient() {
        return FMLEnvironment.getDist() == Dist.CLIENT;
    }

    public static void registerClient(IEventBus modBus) {
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.registerCategory(WandKeybinds.cycleModeKey().getCategory());
            e.register(WandKeybinds.cycleModeKey());
            e.register(WandKeybinds.undoKey());
        });

        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) ->
            WandKeybinds.onClientTick(Minecraft.getInstance()));
        NeoForge.EVENT_BUS.addListener((ClientPlayerNetworkEvent.LoggingOut e) ->
            PreviewBoxTracker.clear());
        NeoForge.EVENT_BUS.addListener((InputEvent.MouseScrollingEvent e) -> {
            if (WandKeybinds.onMouseScroll(e.getScrollDeltaY())) {
                e.setCanceled(true);
            }
        });
        NeoForge.EVENT_BUS.addListener((RenderLevelStageEvent.AfterTranslucentBlocks e) ->
            VersionBootstrap.renderPreview(
                e.getPoseStack(),
                VersionBridge.Holder.get().getMainCamera(Minecraft.getInstance())
            ));
        NeoForge.EVENT_BUS.addListener((RenderHudEvent.Post e) ->
            WandHudOverlay.render(new WandHudOverlay.HudPainter() {
                @Override
                public void fill(int x1, int y1, int x2, int y2, int color) {
                    e.getGuiGraphics().fill(x1, y1, x2, y2, color);
                }

                @Override
                public void drawString(net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
                    e.getGuiGraphics().text(font, text, x, y, color, shadow);
                }
            }));
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        PacketDistributor.sendToPlayer(player, payload);
    }

    public static void sendToServer(CustomPacketPayload payload) {
        ClientPacketDistributor.sendToServer(payload);
    }

    static void playBlockPlaceSound(net.minecraft.server.level.ServerLevel level, net.minecraft.core.BlockPos pos,
            net.minecraft.world.level.block.state.BlockState state) {
        net.minecraft.world.level.block.sounds.BlockSoundSet sounds = state.getSounds(level, pos, null);
        sounds.placeSound().ifPresent(sound ->
            level.playSound(null, pos, sound.value(), net.minecraft.sounds.SoundSource.BLOCKS,
                (sounds.volume() + 1.0f) / 2.0f, sounds.pitch() * 0.8f));
    }
}
