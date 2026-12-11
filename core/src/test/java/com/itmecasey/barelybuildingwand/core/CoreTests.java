package com.itmecasey.barelybuildingwand.core;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CoreTests {

    @Test
    void tierDefaultsMatchSpec() {
        assertEquals(9, WandTier.STONE.defaultMaxBlocks());
        assertEquals(131, WandTier.STONE.defaultDurability());
        assertEquals(27, WandTier.IRON.defaultMaxBlocks());
        assertEquals(250, WandTier.IRON.defaultDurability());
        assertEquals(81, WandTier.DIAMOND.defaultMaxBlocks());
        assertEquals(1561, WandTier.DIAMOND.defaultDurability());
        assertEquals(256, WandTier.NETHERITE.defaultMaxBlocks());
        assertEquals(2031, WandTier.NETHERITE.defaultDurability());
        assertTrue(WandTier.NETHERITE.isFireResistant());
    }

    @Test
    void planBuildRespectsMaxBlocksAndLockModes() {
        Set<GridPos> floor = new HashSet<>();
        for (int x = -3; x <= 3; x++) {
            for (int z = -3; z <= 3; z++) {
                floor.add(new GridPos(x, 64, z));
            }
        }

        GridPos origin = new GridPos(0, 64, 0);
        List<GridPos> stone = WandPlanner.planBuild(
            origin, FaceAxis.UP, LockMode.NO_LOCK, 9,
            floor::contains, pos -> !floor.contains(pos)
        );
        assertEquals(9, stone.size());
        assertTrue(stone.stream().allMatch(p -> p.y() == 65));

        List<GridPos> nsOnly = WandPlanner.planBuild(
            origin, FaceAxis.UP, LockMode.NORTH_SOUTH, 20,
            floor::contains, pos -> !floor.contains(pos)
        );
        assertEquals(7, nsOnly.size());
        assertTrue(nsOnly.stream().allMatch(p -> p.x() == 0 && p.y() == 65));

        List<GridPos> ewOnly = WandPlanner.planBuild(
            origin, FaceAxis.UP, LockMode.EAST_WEST, 20,
            floor::contains, pos -> !floor.contains(pos)
        );
        assertEquals(7, ewOnly.size());
        assertTrue(ewOnly.stream().allMatch(p -> p.z() == 0 && p.y() == 65));
    }

    @Test
    void planSwapOrdersCenterOutward() {
        GridPos origin = new GridPos(10, 70, 10);
        List<GridPos> positions = WandPlanner.planSwap(origin, FaceAxis.UP, SwapperArea.AREA_3X3, p -> true);
        assertEquals(9, positions.size());
        assertEquals(origin, positions.getFirst());
    }

    @Test
    void undoHistoryCapsAtTenSteps() {
        UndoHistory history = new UndoHistory();
        UUID player = UUID.randomUUID();
        for (int i = 0; i < 12; i++) {
            history.push(player, new UndoHistory.UndoAction(
                List.of(new UndoHistory.UndoEntry("minecraft:overworld", i, 64, 0, "minecraft:air", "minecraft:stone")),
                false
            ));
        }
        assertEquals(10, history.size(player));
        UndoHistory.UndoAction top = history.pop(player);
        assertNotNull(top);
        assertEquals(11, top.entries().getFirst().x());
        for (int i = 0; i < 9; i++) {
            assertNotNull(history.pop(player));
        }
        assertNull(history.pop(player));
    }
}
