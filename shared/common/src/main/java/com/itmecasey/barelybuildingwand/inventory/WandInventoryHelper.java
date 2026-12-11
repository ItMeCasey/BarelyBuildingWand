package com.itmecasey.barelybuildingwand.inventory;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * Counts, consumes, and returns items across the player's inventory, off-hand, Shulker Boxes, and Bundles.
 */
public final class WandInventoryHelper {

    private WandInventoryHelper() {}

    public static int countAvailable(Player player, Item targetItem) {
        if (targetItem == null) {
            return 0;
        }
        int total = 0;
        Inventory inv = player.getInventory();
        VersionBridge bridge = VersionBridge.Holder.get();

        // Check off-hand + main inventory
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(targetItem)) {
                total += stack.getCount();
            } else {
                total += bridge.countItemsInContainer(stack, targetItem);
            }
        }
        return total;
    }

    /**
     * Consumes up to {@code needed} items of {@code targetItem} from off-hand, main inventory,
     * Shulker Boxes, and Bundles.
     *
     * @return the number of items actually consumed
     */
    public static int consume(Player player, Item targetItem, int needed) {
        if (needed <= 0 || targetItem == null) {
            return 0;
        }
        int remaining = needed;
        Inventory inv = player.getInventory();
        VersionBridge bridge = VersionBridge.Holder.get();

        // 1. Prefer off-hand and direct inventory stacks first
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(targetItem)) {
                int take = Math.min(remaining, stack.getCount());
                stack.shrink(take);
                remaining -= take;
                if (stack.isEmpty()) {
                    inv.setItem(i, ItemStack.EMPTY);
                }
            }
        }

        // 2. Then pull from Shulker Boxes and Bundles in inventory
        for (int i = 0; i < inv.getContainerSize() && remaining > 0; i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && !stack.is(targetItem)) {
                int taken = bridge.consumeItemsFromContainer(stack, targetItem, remaining);
                remaining -= taken;
            }
        }

        if (remaining < needed) {
            inv.setChanged();
        }
        return needed - remaining;
    }

    public static void giveOrDrop(Player player, List<ItemStack> stacks) {
        List<ItemStack> merged = new ArrayList<>();
        for (ItemStack s : stacks) {
            if (!s.isEmpty()) {
                merged.add(s.copy());
            }
        }
        for (ItemStack stack : merged) {
            if (!player.getInventory().add(stack)) {
                dropInWorld(player, stack);
            }
        }
        player.getInventory().setChanged();
    }

    public static void giveOrDropSingle(Player player, Item item, int count) {
        int remaining = count;
        int maxStack = Math.max(1, item.getDefaultMaxStackSize());
        while (remaining > 0) {
            int batch = Math.min(remaining, maxStack);
            ItemStack stack = new ItemStack(item, batch);
            if (!player.getInventory().add(stack)) {
                dropInWorld(player, stack);
            }
            remaining -= batch;
        }
        player.getInventory().setChanged();
    }

    private static void dropInWorld(Player player, ItemStack stack) {
        if (!stack.isEmpty() && !player.level().isClientSide()) {
            ItemEntity entity = new ItemEntity(
                player.level(),
                player.getX(),
                player.getEyeY() - 0.3,
                player.getZ(),
                stack
            );
            entity.setNoPickUpDelay();
            player.level().addFreshEntity(entity);
        }
    }
}
