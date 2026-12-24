package com.itmecasey.barelybuildingwand.forge;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.WandConfig;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.platform.PlatformBridge;
import com.itmecasey.barelybuildingwand.registry.WandRegistry;
import com.itmecasey.barelybuildingwand.version.VersionBootstrap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(WandConstants.MOD_ID)
public final class WandForge implements PlatformBridge {
    private static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, WandConstants.MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, WandConstants.MOD_ID);

    public WandForge(FMLJavaModLoadingContext context) {
        VersionBootstrap.init();
        PlatformBridge.Holder.set(this);
        WandConfig.load(FMLPaths.CONFIGDIR.get().resolve("barelybuildingwand.json"));

        for (WandTier tier : WandTier.values()) {
            RegistryObject<Item> item = ITEMS.register(tier.id(), () -> WandRegistry.createBuildingWand(tier));
            WandRegistry.registerBuildingWand(tier, item);
        }

        RegistryObject<Item> swapper = ITEMS.register(WandRegistry.SWAPPER_WAND_ID, WandRegistry::createSwapperWand);
        WandRegistry.registerSwapperWand(swapper);

        RegistryObject<CreativeModeTab> tab = TABS.register(WandRegistry.CREATIVE_TAB_ID, WandRegistry::createCreativeTab);
        WandRegistry.registerCreativeTab(tab);

        ForgeHooks.registerModBus(context, ITEMS, TABS);
        ForgeHooks.registerCommon();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeHooks.registerClient(context);
        }
    }

    @Override
    public void sendToClient(ServerPlayer player, CustomPacketPayload payload) {
        ForgeHooks.sendToClient(player, payload);
    }

    @Override
    public void sendToServer(CustomPacketPayload payload) {
        ForgeHooks.sendToServer(payload);
    }

    @Override
    public boolean playBlockPlaceSound(ServerLevel level, BlockPos pos, BlockState state) {
        ForgeSounds.playPlace(level, pos, state);
        return true;
    }
}
