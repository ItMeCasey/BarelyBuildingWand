package com.itmecasey.barelybuildingwand.core;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * JSON configuration for Barely Building Wand.
 */
public final class WandConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger("BarelyBuildingWand");
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static WandConfig instance = new WandConfig();

    public int stoneMaxBlocks = 9;
    public int ironMaxBlocks = 27;
    public int diamondMaxBlocks = 81;
    public int netheriteMaxBlocks = 256;

    public int stoneDurability = 131;
    public int ironDurability = 250;
    public int diamondDurability = 1561;
    public int netheriteDurability = 2031;
    public int swapperDurability = 1561;

    public int undoHistorySize = 10;
    public boolean showHudOverlay = true;

    public static WandConfig get() {
        return instance;
    }

    public int getMaxBlocks(WandTier tier) {
        return switch (tier) {
            case STONE -> Math.max(1, stoneMaxBlocks);
            case IRON -> Math.max(1, ironMaxBlocks);
            case DIAMOND -> Math.max(1, diamondMaxBlocks);
            case NETHERITE -> Math.max(1, netheriteMaxBlocks);
        };
    }

    public int getDurability(WandTier tier) {
        return switch (tier) {
            case STONE -> Math.max(1, stoneDurability);
            case IRON -> Math.max(1, ironDurability);
            case DIAMOND -> Math.max(1, diamondDurability);
            case NETHERITE -> Math.max(1, netheriteDurability);
        };
    }

    public static void load(Path configPath) {
        if (Files.exists(configPath)) {
            try {
                String json = Files.readString(configPath);
                WandConfig loaded = GSON.fromJson(json, WandConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (Exception e) {
                LOGGER.warn("Failed to read config at {}, using defaults", configPath, e);
            }
        }
        save(configPath);
    }

    public static void save(Path configPath) {
        try {
            if (configPath.getParent() != null) {
                Files.createDirectories(configPath.getParent());
            }
            Files.writeString(configPath, GSON.toJson(instance));
        } catch (IOException e) {
            LOGGER.warn("Failed to save config at {}", configPath, e);
        }
    }
}
