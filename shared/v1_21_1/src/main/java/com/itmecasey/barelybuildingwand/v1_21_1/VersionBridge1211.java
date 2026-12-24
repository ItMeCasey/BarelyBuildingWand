package com.itmecasey.barelybuildingwand.v1_21_1;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class VersionBridge1211 implements VersionBridge {

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().location().toString();
    }

    @Override
    public String getBlockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    @Override
    public Block getBlockById(String id) {
        ResourceLocation rl = ResourceLocation.tryParse(id);
        return rl == null ? Blocks.AIR : BuiltInRegistries.BLOCK.get(rl);
    }

    @Override
    public String getItemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> createPayloadType(String path) {
        return new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(WandConstants.MOD_ID, path));
    }

    @Override
    public Item createBuildingWandItem(WandTier tier) {
        Item.Properties props = new Item.Properties()
            .durability(tier.durability())
            .stacksTo(1);
        if (tier.isFireResistant()) {
            props.fireResistant();
        }
        return new BuildingWandItem(tier, props) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
                addWandTooltip(stack, tooltipComponents::add);
                super.appendHoverText(stack, context, tooltipComponents, flag);
            }

            @Override
            public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
                return switch (tier) {
                    case STONE -> repair.is(ItemTags.STONE_TOOL_MATERIALS);
                    case IRON -> repair.is(Items.IRON_INGOT);
                    case DIAMOND -> repair.is(Items.DIAMOND);
                    case NETHERITE -> repair.is(Items.NETHERITE_INGOT);
                };
            }

            @SuppressWarnings("deprecation") // Forge and NeoForge add one with the item stack, which asks this one
            @Override
            public int getEnchantmentValue() {
                return 15;
            }
        };
    }

    @Override
    public Item createSwapperWandItem(String path, int durability) {
        Item.Properties props = new Item.Properties()
            .durability(durability)
            .stacksTo(1);
        return new BlockSwapperWandItem(props) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag flag) {
                addWandTooltip(stack, tooltipComponents::add);
                super.appendHoverText(stack, context, tooltipComponents, flag);
            }

            @Override
            public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair) {
                return repair.is(Items.DIAMOND);
            }

            @SuppressWarnings("deprecation") // Forge and NeoForge add one with the item stack, which asks this one
            @Override
            public int getEnchantmentValue() {
                return 15;
            }
        };
    }

    @Override
    public String getCustomTagString(ItemStack stack, String key, String defaultValue) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return defaultValue;
        }
        CompoundTag tag = data.copyTag();
        return tag.contains(key) ? tag.getString(key) : defaultValue;
    }

    @Override
    public void setCustomTagString(ItemStack stack, String key, String value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putString(key, value));
    }

    @Override
    public int getCustomTagInt(ItemStack stack, String key, int defaultValue) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        if (data == null) {
            return defaultValue;
        }
        CompoundTag tag = data.copyTag();
        return tag.contains(key) ? tag.getInt(key) : defaultValue;
    }

    @Override
    public void setCustomTagInt(ItemStack stack, String key, int value) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> tag.putInt(key, value));
    }

    @Override
    public void hurtAndBreak(ItemStack stack, int amount, ServerLevel level, ServerPlayer player) {
        stack.hurtAndBreak(amount, level, player, item -> {});
    }

    @SuppressWarnings("deprecation") // deprecated on NeoForge only, which plays its own
    @Override
    public void playBlockPlaceSound(ServerLevel level, net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state) {
        if (com.itmecasey.barelybuildingwand.platform.PlatformBridge.Holder.get().playBlockPlaceSound(level, pos, state)) return;
        net.minecraft.world.level.block.SoundType soundType = state.getSoundType();
        level.playSound(null, pos, soundType.getPlaceSound(), net.minecraft.sounds.SoundSource.BLOCKS,
            (soundType.getVolume() + 1.0f) / 2.0f, soundType.getPitch() * 0.8f);
    }

    @Override
    public int countItemsInContainer(ItemStack containerStack, Item targetItem) {
        int total = 0;
        ItemContainerContents container = containerStack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStack s : container.nonEmptyItems()) {
                if (s.is(targetItem)) {
                    total += s.getCount();
                }
            }
        }
        BundleContents bundle = containerStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStack s : bundle.items()) {
                if (s.is(targetItem)) {
                    total += s.getCount();
                }
            }
        }
        return total;
    }

    @Override
    public int consumeItemsFromContainer(ItemStack containerStack, Item targetItem, int needed) {
        int remaining = needed;

        ItemContainerContents container = containerStack.get(DataComponents.CONTAINER);
        if (container != null && remaining > 0) {
            List<ItemStack> items = container.stream().map(ItemStack::copy).toList();
            List<ItemStack> updated = new ArrayList<>(items.size());
            boolean changed = false;
            for (ItemStack s : items) {
                if (!s.isEmpty() && s.is(targetItem) && remaining > 0) {
                    int take = Math.min(remaining, s.getCount());
                    s.shrink(take);
                    remaining -= take;
                    changed = true;
                }
                updated.add(s);
            }
            if (changed) {
                containerStack.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(updated));
            }
        }

        BundleContents bundle = containerStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null && remaining > 0) {
            BundleContents.Mutable mutable = new BundleContents.Mutable(bundle);
            List<ItemStack> kept = new ArrayList<>();
            boolean changed = false;
            ItemStack s;
            while ((s = mutable.removeOne()) != null && !s.isEmpty()) {
                if (s.is(targetItem) && remaining > 0) {
                    int take = Math.min(remaining, s.getCount());
                    s.shrink(take);
                    remaining -= take;
                    changed = true;
                }
                if (!s.isEmpty()) {
                    kept.add(s);
                }
            }
            if (changed) {
                for (int i = kept.size() - 1; i >= 0; i--) {
                    mutable.tryInsert(kept.get(i));
                }
                containerStack.set(DataComponents.BUNDLE_CONTENTS, mutable.toImmutable());
            }
        }

        return needed - remaining;
    }

    @Override
    public List<ItemStack> getContainerItems(ItemStack containerStack) {
        List<ItemStack> result = new ArrayList<>();
        ItemContainerContents container = containerStack.get(DataComponents.CONTAINER);
        if (container != null) {
            container.nonEmptyItems().forEach(s -> result.add(s.copy()));
        }
        BundleContents bundle = containerStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            bundle.items().forEach(s -> result.add(s.copy()));
        }
        return result;
    }

    @Override
    public Camera getMainCamera(Minecraft mc) {
        return mc.gameRenderer.getMainCamera();
    }

    @Override
    public void sendActionBar(Player player, Component message) {
        player.displayClientMessage(message, true);
    }

    @Override
    public KeyMapping createKeyMapping(String name, int keyCode) {
        return new KeyMapping(name, InputConstants.Type.KEYSYM, keyCode, "key.categories.barelybuildingwand");
    }

    @Override
    public boolean isScreenOpen(Minecraft mc) {
        return mc.screen != null;
    }

    @Override
    public boolean isHudHidden(Minecraft mc) {
        return mc.options.hideGui;
    }

    @Override
    public void runOnClientTick(Consumer<Minecraft> listener) {
        // Handled by loader client tick hooks
    }
}
