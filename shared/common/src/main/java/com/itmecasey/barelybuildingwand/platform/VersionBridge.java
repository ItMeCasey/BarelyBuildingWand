package com.itmecasey.barelybuildingwand.platform;

import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.Consumer;

/**
 * Isolates Minecraft 1.21.1 vs 26.1.2 vs 26.2/26.3 API differences.
 */
public interface VersionBridge {

    final class Holder {
        private static VersionBridge instance;

        private Holder() {}

        public static void set(VersionBridge bridge) {
            instance = bridge;
        }

        public static VersionBridge get() {
            if (instance == null) {
                throw new IllegalStateException("VersionBridge not initialized!");
            }
            return instance;
        }
    }

    String getDimensionId(Level level);

    String getBlockId(Block block);

    Block getBlockById(String id);

    String getItemId(Item item);

    <T extends CustomPacketPayload> CustomPacketPayload.Type<T> createPayloadType(String path);

    Item createBuildingWandItem(com.itmecasey.barelybuildingwand.core.WandTier tier);

    Item createSwapperWandItem(String path, int durability);

    String getCustomTagString(ItemStack stack, String key, String defaultValue);

    void setCustomTagString(ItemStack stack, String key, String value);

    int getCustomTagInt(ItemStack stack, String key, int defaultValue);

    void setCustomTagInt(ItemStack stack, String key, int value);

    void hurtAndBreak(ItemStack stack, int amount, ServerLevel level, ServerPlayer player);

    void playBlockPlaceSound(ServerLevel level, BlockPos pos, BlockState state);

    /**
     * Counts how many items matching {@code targetItem} are inside a shulker box or bundle stack.
     */
    int countItemsInContainer(ItemStack containerStack, Item targetItem);

    /**
     * Consumes up to {@code needed} items matching {@code targetItem} from a shulker box or bundle stack.
     *
     * @return the actual number of items consumed
     */
    int consumeItemsFromContainer(ItemStack containerStack, Item targetItem, int needed);

    /**
     * Returns all ItemStacks stored in a shulker box or bundle (for inspection).
     */
    List<ItemStack> getContainerItems(ItemStack containerStack);

    Camera getMainCamera(Minecraft mc);

    void sendActionBar(Player player, Component message);

    KeyMapping createKeyMapping(String name, int keyCode);

    boolean isScreenOpen(Minecraft mc);

    boolean isHudHidden(Minecraft mc);

    void runOnClientTick(Consumer<Minecraft> listener);
}
