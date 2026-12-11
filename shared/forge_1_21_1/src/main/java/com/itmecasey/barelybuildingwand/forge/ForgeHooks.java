package com.itmecasey.barelybuildingwand.forge;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.WandHudOverlay;
import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import org.joml.Matrix4f;

public final class ForgeHooks {
    private static SimpleChannel channel;

    private ForgeHooks() {}

    public static void registerModBus(
        FMLJavaModLoadingContext context,
        DeferredRegister<Item> items,
        DeferredRegister<CreativeModeTab> tabs
    ) {
        IEventBus modBus = context.getModEventBus();
        items.register(modBus);
        tabs.register(modBus);
        modBus.addListener(ForgeHooks::onBuildCreativeTab);
    }

    private static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            for (WandTier tier : WandTier.values()) {
                event.accept(WandRegistry.getBuildingWand(tier));
            }
            event.accept(WandRegistry.getSwapperWand());
        }
    }

    public static void registerCommon() {
        channel = ChannelBuilder.named(ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, "main"))
            .networkProtocolVersion(1)
            .simpleChannel();

        channel.messageBuilder(WandPayloads.CycleModePayload.class, 0)
            .encoder((p, buf) -> WandPayloads.CycleModePayload.CODEC.encode(buf, p))
            .decoder(WandPayloads.CycleModePayload.CODEC::decode)
            .consumerMainThread((p, ctx) -> {
                ServerPlayer sp = ctx.getSender();
                if (sp != null) {
                    WandPayloads.handleCycleModeServer(sp, p);
                }
            })
            .add();

        channel.messageBuilder(WandPayloads.UndoPayload.class, 1)
            .encoder((p, buf) -> WandPayloads.UndoPayload.CODEC.encode(buf, p))
            .decoder(WandPayloads.UndoPayload.CODEC::decode)
            .consumerMainThread((p, ctx) -> {
                ServerPlayer sp = ctx.getSender();
                if (sp != null) {
                    WandPayloads.handleUndoServer(sp);
                }
            })
            .add();

        MinecraftForge.EVENT_BUS.register(ForgeHooks.class);
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
        IEventBus modBus = context.getModEventBus();
        modBus.addListener((RegisterKeyMappingsEvent e) -> {
            e.register(WandKeybinds.cycleModeKey());
            e.register(WandKeybinds.undoKey());
        });
        modBus.addListener((AddGuiOverlayLayersEvent e) -> e.getLayeredDraw().add(
            ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, "hud"),
            (graphics, delta) -> WandHudOverlay.render(new WandHudOverlay.HudPainter() {
                @Override
                public void fill(int x1, int y1, int x2, int y2, int color) {
                    graphics.fill(x1, y1, x2, y2, color);
                }

                @Override
                public void drawString(net.minecraft.client.gui.Font font, net.minecraft.network.chat.Component text, int x, int y, int color, boolean shadow) {
                    graphics.drawString(font, text, x, y, color, shadow);
                }
            })
        ));
        MinecraftForge.EVENT_BUS.register(ClientEvents.class);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        WandUndoManager.clearAll();
    }

    public static final class ClientEvents {
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent.Post event) {
            WandKeybinds.onClientTick(Minecraft.getInstance());
        }

        @SubscribeEvent
        public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
            if (WandKeybinds.onMouseScroll(event.getDeltaY())) {
                event.setCanceled(true);
            }
        }

        @SubscribeEvent
        public static void onRenderLevel(RenderLevelStageEvent event) {
            if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
                Object raw = event.getPoseStack();
                PoseStack ps;
                if (raw instanceof PoseStack stack) {
                    ps = stack;
                } else if (raw instanceof Matrix4f mat) {
                    ps = new PoseStack();
                    ps.mulPose(mat);
                } else {
                    ps = new PoseStack();
                }
                VersionBootstrap.renderPreview(ps, event.getCamera());
            }
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            PreviewBoxTracker.clear();
        }
    }

    public static void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.PLAYER.with(player));
        }
    }

    public static void sendToServer(CustomPacketPayload payload) {
        if (channel != null) {
            channel.send(payload, PacketDistributor.SERVER.noArg());
        }
    }
}
