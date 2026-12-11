package com.itmecasey.barelybuildingwand.neoforge;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.WandConfig;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.network.WandPayloads;
import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import com.itmecasey.barelybuildingwand.world.WandUndoManager;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(WandConstants.MOD_ID)
public final class WandNeoForge {
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(WandConstants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WandConstants.MOD_ID);

    public WandNeoForge(IEventBus modBus) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(new NeoForgePlatformBridge());
        WandConfig.load(FMLPaths.CONFIGDIR.get().resolve("barelybuildingwand.json"));

        for (WandTier tier : WandTier.values()) {
            DeferredItem<Item> item = ITEMS.register(tier.id(), () -> WandRegistry.createBuildingWand(tier));
            WandRegistry.registerBuildingWand(tier, item);
        }

        DeferredItem<Item> swapper = ITEMS.register(WandRegistry.SWAPPER_WAND_ID, WandRegistry::createSwapperWand);
        WandRegistry.registerSwapperWand(swapper);

        DeferredHolder<CreativeModeTab, CreativeModeTab> tab =
            TABS.register(WandRegistry.CREATIVE_TAB_ID, WandRegistry::createCreativeTab);
        WandRegistry.registerCreativeTab(tab);

        ITEMS.register(modBus);
        TABS.register(modBus);

        modBus.addListener(this::onRegisterPayloads);
        modBus.addListener(this::onBuildCreativeTab);

        NeoForge.EVENT_BUS.addListener((ServerStoppingEvent e) -> WandUndoManager.clearAll());
        if (NeoForgeHooks.isClient()) {
            NeoForgeHooks.registerClient(modBus);
        }
    }

    private void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToServer(
            WandPayloads.CycleModePayload.TYPE,
            WandPayloads.CycleModePayload.CODEC,
            (payload, context) -> context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer sp) {
                    WandPayloads.handleCycleModeServer(sp, payload);
                }
            })
        );
        registrar.playToServer(
            WandPayloads.UndoPayload.TYPE,
            WandPayloads.UndoPayload.CODEC,
            (payload, context) -> context.enqueueWork(() -> {
                if (context.player() instanceof ServerPlayer sp) {
                    WandPayloads.handleUndoServer(sp);
                }
            })
        );
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            for (WandTier tier : WandTier.values()) {
                event.accept(WandRegistry.getBuildingWand(tier));
            }
            event.accept(WandRegistry.getSwapperWand());
        }
    }
}
