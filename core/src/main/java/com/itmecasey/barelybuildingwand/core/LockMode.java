package com.itmecasey.barelybuildingwand.core;

/**
 * Directional lock modes for Building Wands.
 */
public enum LockMode {
    NO_LOCK("no_lock", "No Lock"),
    NORTH_SOUTH("north_south", "North-South"),
    EAST_WEST("east_west", "East-West"),
    HORIZONTAL("horizontal", "Horizontal"),
    VERTICAL("vertical", "Vertical");

    private final String id;
    private final String displayName;

    LockMode(String id, String displayName) {
        this.id = id;
        this.displayName = displayName;
    }

    public String id() {
        return id;
    }

    public String displayName() {
        return displayName;
    }

    public LockMode next() {
        LockMode[] values = values();
        return values[(ordinal() + 1) % values.length];
    }

    public static LockMode fromId(String id) {
        if (id != null) {
            for (LockMode mode : values()) {
                if (mode.id.equals(id)) {
                    return mode;
                }
            }
        }
        return NO_LOCK;
    }
}
