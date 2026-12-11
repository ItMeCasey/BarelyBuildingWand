package com.itmecasey.barelybuildingwand.client;

import java.util.Collections;
import java.util.List;

/**
 * Stores the current frame's wireframe preview boxes for wand aiming.
 */
public final class PreviewBoxTracker {

    public record PreviewBox(int x, int y, int z, int rgb) {}

    private static volatile List<PreviewBox> currentBoxes = List.of();

    private PreviewBoxTracker() {}

    public static void setBoxes(List<PreviewBox> boxes) {
        currentBoxes = boxes.isEmpty() ? List.of() : List.copyOf(boxes);
    }

    public static void clear() {
        currentBoxes = List.of();
    }

    public static List<PreviewBox> snapshot() {
        return currentBoxes;
    }
}
