package com.itmecasey.barelybuildingwand.registry;

import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.core.WandConfig;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Shared item and creative tab registry references across all loaders.
 */
public final class WandRegistry {

    public static final String SWAPPER_WAND_ID = "block_swapper_wand";
    public static final String CREATIVE_TAB_ID = "barelybuildingwand_tab";

    private static final Map<WandTier, Supplier<Item>> WAND_ITEMS = new EnumMap<>(WandTier.class);
    private static Supplier<Item> swapperWandItem;
    private static Supplier<CreativeModeTab> creativeTab;

    private WandRegistry() {}

    public static Item createBuildingWand(WandTier tier) {
        return VersionBridge.Holder.get().createBuildingWandItem(tier);
    }

    public static Item createSwapperWand() {
        return VersionBridge.Holder.get().createSwapperWandItem(SWAPPER_WAND_ID, WandConfig.get().swapperDurability);
    }

    @SuppressWarnings("deprecation") // Forge and NeoForge add builder() without arguments; this is the one every loader has
    public static CreativeModeTab createCreativeTab() {
        return CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
            .title(Component.translatable("itemGroup.barelybuildingwand"))
            .icon(() -> new ItemStack(getBuildingWand(WandTier.DIAMOND)))
            .displayItems((params, output) -> {
                for (WandTier tier : WandTier.values()) {
                    output.accept(getBuildingWand(tier));
                }
                output.accept(getSwapperWand());
            })
            .build();
    }

    public static void registerBuildingWand(WandTier tier, Supplier<Item> supplier) {
        WAND_ITEMS.put(tier, supplier);
    }

    public static void registerSwapperWand(Supplier<Item> supplier) {
        swapperWandItem = supplier;
    }

    public static void registerCreativeTab(Supplier<CreativeModeTab> supplier) {
        creativeTab = supplier;
    }

    public static Item getBuildingWand(WandTier tier) {
        Supplier<Item> s = WAND_ITEMS.get(tier);
        if (s == null) {
            throw new IllegalStateException("Wand not registered for tier: " + tier);
        }
        return s.get();
    }

    public static Item getSwapperWand() {
        if (swapperWandItem == null) {
            throw new IllegalStateException("Swapper wand not registered!");
        }
        return swapperWandItem.get();
    }

    public static CreativeModeTab getCreativeTab() {
        if (creativeTab == null) {
            throw new IllegalStateException("Creative tab not registered!");
        }
        return creativeTab.get();
    }
}
