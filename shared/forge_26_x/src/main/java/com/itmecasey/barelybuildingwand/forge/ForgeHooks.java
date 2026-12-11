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
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.AddGuiOverlayLayersEvent;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.ChannelBuilder;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;

@Mod.EventBusSubscriber(modid = WandConstants.MOD_ID)
public final class ForgeHooks {
    private static SimpleChannel channel;

    private ForgeHooks() {}

    public static void registerModBus(
        FMLJavaModLoadingContext context,
        DeferredRegister<Item> items,
        DeferredRegister<CreativeModeTab> tabs
    ) {
        var modBusGroup = context.getModBusGroup();
        items.register(modBusGroup);
        tabs.register(modBusGroup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(ForgeHooks::onBuildCreativeTab);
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
        channel = ChannelBuilder.named(Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, "main"))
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
    }

    public static void registerClient(FMLJavaModLoadingContext context) {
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

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        WandUndoManager.clearAll();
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

        @SubscribeEvent
        public static boolean onRenderHighlight(RenderHighlightEvent.Block event) {
            event.setCustomRenderer((source, stack, translucent, state) -> {
                if (!translucent) {
                    VersionBootstrap.renderPreview(stack, event.getCamera());
                }
            });
            return false;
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
