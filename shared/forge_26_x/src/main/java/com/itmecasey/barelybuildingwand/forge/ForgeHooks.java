package com.itmecasey.barelybuildingwand.forge;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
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
        BuildCreativeModeTabContentsEvent.BUS.addListener(CreativeTab::build);
    }

    // Kept off ForgeHooks: it is an event subscriber class, and Forge's strict checks reject any method there
    // that takes an event without @SubscribeEvent.
    private static final class CreativeTab {
        static void build(BuildCreativeModeTabContentsEvent event) {
            if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
                for (WandTier tier : WandTier.values()) {
                    event.accept(WandRegistry.getBuildingWand(tier));
                }
                event.accept(WandRegistry.getSwapperWand());
            }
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
        ForgeClientHooks.register(context);
    }

    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        WandUndoManager.clearAll();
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
