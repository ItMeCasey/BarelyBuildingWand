package com.itmecasey.barelybuildingwand.core;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Per-player bounded undo stack for Building Wand placements and Swapper Wand exchanges.
 */
public final class UndoHistory {

    public record UndoEntry(
        String dimensionId,
        int x,
        int y,
        int z,
        String previousBlockId,
        String placedBlockId
    ) {}

    public record UndoAction(List<UndoEntry> entries, boolean isSwap) {}

    private final Map<UUID, Deque<UndoAction>> stacks = new ConcurrentHashMap<>();

    public void push(UUID playerId, UndoAction action) {
        if (action == null || action.entries().isEmpty()) {
            return;
        }
        int maxDepth = Math.max(1, WandConfig.get().undoHistorySize);
        Deque<UndoAction> deque = stacks.computeIfAbsent(playerId, id -> new ArrayDeque<>());
        synchronized (deque) {
            deque.push(action);
            while (deque.size() > maxDepth) {
                deque.removeLast();
            }
        }
    }

    public UndoAction pop(UUID playerId) {
        Deque<UndoAction> deque = stacks.get(playerId);
        if (deque == null) {
            return null;
        }
        synchronized (deque) {
            return deque.poll();
        }
    }

    public int size(UUID playerId) {
        Deque<UndoAction> deque = stacks.get(playerId);
        if (deque == null) {
            return 0;
        }
        synchronized (deque) {
            return deque.size();
        }
    }

    public void clearPlayer(UUID playerId) {
        stacks.remove(playerId);
    }

    public void clearAll() {
        stacks.clear();
    }
}
