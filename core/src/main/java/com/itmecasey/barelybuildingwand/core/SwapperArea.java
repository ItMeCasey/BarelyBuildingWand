package com.itmecasey.barelybuildingwand.core;

/**
 * Selectable square swap areas for the Block Swapper Wand.
 */
public enum SwapperArea {
    AREA_1X1(0, "1x1"),
    AREA_3X3(1, "3x3"),
    AREA_5X5(2, "5x5"),
    AREA_7X7(3, "7x7");

    private final int radius;
    private final String displayName;

    SwapperArea(int radius, String displayName) {
        this.radius = radius;
        this.displayName = displayName;
    }

    public int radius() {
        return radius;
    }

    public String displayName() {
        return displayName;
    }

    public SwapperArea next() {
        SwapperArea[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static SwapperArea fromRadius(int radius) {
        for (SwapperArea area : values()) {
            if (area.radius == radius) {
                return area;
            }
        }
        return AREA_3X3;
    }
}
