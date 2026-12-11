package com.itmecasey.barelybuildingwand.core;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Pure-Java placement and block-swapping planners for Building Wands and the Swapper Wand.
 */
public final class WandPlanner {

    private WandPlanner() {}

    /**
     * Plans block placements for a Building Wand starting from {@code origin} on {@code face}.
     *
     * @return ordered list of target positions where new blocks should be placed (up to {@code maxBlocks})
     */
    public static List<GridPos> planBuild(
        GridPos origin,
        FaceAxis face,
        LockMode lockMode,
        int maxBlocks,
        Predicate<GridPos> matchesOriginBlock,
        Predicate<GridPos> canPlaceAt
    ) {
        if (maxBlocks <= 0 || !matchesOriginBlock.test(origin)) {
            return List.of();
        }

        List<GridPos> stepDirs = buildStepDirections(face, lockMode);
        List<GridPos> results = new ArrayList<>();
        Set<GridPos> visited = new HashSet<>();
        Queue<GridPos> queue = new ArrayDeque<>();

        visited.add(origin);
        queue.add(origin);

        // Safety cap on visited source blocks so huge surfaces don't scan unboundedly
        int maxVisited = Math.max(maxBlocks * 4, maxBlocks + 64);

        while (!queue.isEmpty() && results.size() < maxBlocks && visited.size() < maxVisited) {
            GridPos current = queue.poll();
            GridPos target = current.offset(face);
            if (canPlaceAt.test(target)) {
                results.add(target);
                if (results.size() >= maxBlocks) {
                    break;
                }
            }

            for (GridPos dir : stepDirs) {
                GridPos next = current.offset(dir.x(), dir.y(), dir.z());
                if (visited.contains(next)) {
                    continue;
                }
                if (matchesOriginBlock.test(next)) {
                    visited.add(next);
                    queue.add(next);
                }
            }
        }

        return results;
    }

    /**
     * Plans target positions for the Block Swapper Wand on the plane of {@code face}.
     * Positions are ordered center-outward.
     */
    public static List<GridPos> planSwap(
        GridPos origin,
        FaceAxis face,
        SwapperArea area,
        Predicate<GridPos> canSwapAt
    ) {
        int r = area.radius();
        record Candidate(GridPos pos, int distSq) {}
        List<Candidate> candidates = new ArrayList<>((2 * r + 1) * (2 * r + 1));

        for (int u = -r; u <= r; u++) {
            for (int v = -r; v <= r; v++) {
                int dx = u * face.ux() + v * face.vx();
                int dy = u * face.uy() + v * face.vy();
                int dz = u * face.uz() + v * face.vz();
                GridPos pos = origin.offset(dx, dy, dz);
                if (canSwapAt.test(pos)) {
                    candidates.add(new Candidate(pos, u * u + v * v));
                }
            }
        }

        candidates.sort(Comparator.comparingInt(Candidate::distSq));
        List<GridPos> ordered = new ArrayList<>(candidates.size());
        for (Candidate c : candidates) {
            ordered.add(c.pos());
        }
        return ordered;
    }

    private static List<GridPos> buildStepDirections(FaceAxis face, LockMode lockMode) {
        List<GridPos> dirs = new ArrayList<>(4);
        addAxisIfAllowed(dirs, face.ux(), face.uy(), face.uz(), lockMode);
        addAxisIfAllowed(dirs, face.vx(), face.vy(), face.vz(), lockMode);
        return dirs;
    }

    private static void addAxisIfAllowed(List<GridPos> dirs, int ax, int ay, int az, LockMode lockMode) {
        boolean allowed = switch (lockMode) {
            case NO_LOCK -> true;
            case NORTH_SOUTH -> az != 0;
            case EAST_WEST -> ax != 0;
            case HORIZONTAL -> ay == 0;
            case VERTICAL -> ay != 0;
        };
        if (allowed) {
            dirs.add(new GridPos(ax, ay, az));
            dirs.add(new GridPos(-ax, -ay, -az));
        }
    }
}
