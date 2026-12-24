package com.itmecasey.barelybuildingwand.v26_4;

import com.itmecasey.barelybuildingwand.WandConstants;
import com.itmecasey.barelybuildingwand.core.WandTier;
import com.itmecasey.barelybuildingwand.item.BlockSwapperWandItem;
import com.itmecasey.barelybuildingwand.item.BuildingWandItem;
import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class VersionBridge264 implements VersionBridge {

    private static KeyMapping.Category cachedCategory;

    @Override
    public String getDimensionId(Level level) {
        return level.dimension().identifier().toString();
    }

    @Override
    public String getBlockId(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).toString();
    }

    @Override
    public Block getBlockById(String id) {
        Identifier rl = Identifier.tryParse(id);
        return rl == null ? Blocks.AIR : BuiltInRegistries.BLOCK.getValue(rl);
    }

    @Override
    public String getItemId(Item item) {
        return BuiltInRegistries.ITEM.getKey(item).toString();
    }

    @Override
    public <T extends CustomPacketPayload> CustomPacketPayload.Type<T> createPayloadType(String path) {
        return new CustomPacketPayload.Type<>(Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, path));
    }

    @Override
    public Item createBuildingWandItem(WandTier tier) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, tier.id()));
        Item.Properties props = new Item.Properties()
            .setId(key)
            .durability(tier.durability())
            .stacksTo(1)
            .enchantable(15);
        switch (tier) {
            case STONE -> props.repairable(ItemTags.STONE_TOOL_MATERIALS);
            case IRON -> props.repairable(Items.IRON_INGOT);
            case DIAMOND -> props.repairable(Items.DIAMOND);
            case NETHERITE -> props.repairable(Items.NETHERITE_INGOT);
        }
        if (tier.isFireResistant()) {
            props.fireResistant();
        }
        return new BuildingWandItem(tier, props) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
                addWandTooltip(stack, tooltipAdder);
                super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
            }
        };
    }

    @Override
    public Item createSwapperWandItem(String path, int durability) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM,
            Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, path));
        Item.Properties props = new Item.Properties()
            .setId(key)
            .durability(durability)
            .stacksTo(1)
            .enchantable(15)
            .repairable(Items.DIAMOND);
        return new BlockSwapperWandItem(props) {
            @Override
            public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay tooltipDisplay, Consumer<Component> tooltipAdder, TooltipFlag flag) {
                addWandTooltip(stack, tooltipAdder);
                super.appendHoverText(stack, context, tooltipDisplay, tooltipAdder, flag);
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
        return tag.getStringOr(key, defaultValue);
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
        return tag.getIntOr(key, defaultValue);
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
    public void playBlockPlaceSound(ServerLevel level, BlockPos pos, BlockState state) {
        if (com.itmecasey.barelybuildingwand.platform.PlatformBridge.Holder.get().playBlockPlaceSound(level, pos, state)) return;
        BlockSoundSet soundSet = state.getSounds(level);
        soundSet.placeSound().ifPresent(holder ->
            level.playSound(null, pos, holder.value(), SoundSource.BLOCKS,
                (soundSet.volume() + 1.0f) / 2.0f, soundSet.pitch() * 0.8f));
    }

    @Override
    public int countItemsInContainer(ItemStack containerStack, Item targetItem) {
        int total = 0;
        ItemContainerContents container = containerStack.get(DataComponents.CONTAINER);
        if (container != null) {
            for (ItemStackTemplate tmpl : container.nonEmptyItems()) {
                ItemStack s = tmpl.create();
                if (s.is(targetItem)) {
                    total += s.getCount();
                }
            }
        }
        BundleContents bundle = containerStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            for (ItemStackTemplate tmpl : bundle.items()) {
                ItemStack s = tmpl.create();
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
            List<ItemStack> items = container.itemCopies().toList();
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
            BundleContents.Mutable mutable = bundle.asMutable();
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
            container.nonEmptyItems().forEach(tmpl -> result.add(tmpl.create()));
        }
        BundleContents bundle = containerStack.get(DataComponents.BUNDLE_CONTENTS);
        if (bundle != null) {
            bundle.items().forEach(tmpl -> result.add(tmpl.create()));
        }
        return result;
    }

    @Override
    public Camera getMainCamera(Minecraft mc) {
        return mc.gameRenderer.mainCamera();
    }

    @Override
    public void sendActionBar(Player player, Component message) {
        player.sendOverlayMessage(message);
    }

    @SuppressWarnings("deprecation") // deprecated on NeoForge only, which registers the category in its event
    @Override
    public KeyMapping createKeyMapping(String name, int keyCode) {
        if (cachedCategory == null) {
            Identifier id = Identifier.fromNamespaceAndPath(WandConstants.MOD_ID, "main");
            cachedCategory = com.itmecasey.barelybuildingwand.platform.PlatformBridge.Holder.get().registersKeyCategories()
                ? new KeyMapping.Category(id) : KeyMapping.Category.register(id);
        }
        return new KeyMapping(name, InputConstants.Type.KEYBOARD, keyCode, cachedCategory);
    }

    @Override
    public boolean isScreenOpen(Minecraft mc) {
        return !mc.mouseHandler.isMouseGrabbed();
    }

    @Override
    public boolean isHudHidden(Minecraft mc) {
        return false;
    }

    @Override
    public void runOnClientTick(Consumer<Minecraft> listener) {
        // Handled by loader client tick hooks
    }
}
