package com.itmecasey.barelybuildingwand.core;

/**
 * Defines the 4 progressive tiers of the Building Wand.
 */
public enum WandTier {
    STONE("stone_building_wand", 9, 131, false),
    IRON("iron_building_wand", 27, 250, false),
    DIAMOND("diamond_building_wand", 81, 1561, false),
    NETHERITE("netherite_building_wand", 256, 2031, true);

    private final String id;
    private final int defaultMaxBlocks;
    private final int defaultDurability;
    private final boolean fireResistant;

    WandTier(String id, int defaultMaxBlocks, int defaultDurability, boolean fireResistant) {
        this.id = id;
        this.defaultMaxBlocks = defaultMaxBlocks;
        this.defaultDurability = defaultDurability;
        this.fireResistant = fireResistant;
    }

    public String id() {
        return id;
    }

    public int defaultMaxBlocks() {
        return defaultMaxBlocks;
    }

    public int defaultDurability() {
        return defaultDurability;
    }

    public boolean isFireResistant() {
        return fireResistant;
    }

    public int maxBlocks() {
        return WandConfig.get().getMaxBlocks(this);
    }

    public int durability() {
        return WandConfig.get().getDurability(this);
    }
}
