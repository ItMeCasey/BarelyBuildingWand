package com.itmecasey.barelybuildingwand.core;

/**
 * Pure-Java 3D integer block coordinate.
 */
public record GridPos(int x, int y, int z) {

    public GridPos offset(int dx, int dy, int dz) {
        return new GridPos(x + dx, y + dy, z + dz);
    }

    public GridPos offset(FaceAxis face) {
        return offset(face.dx(), face.dy(), face.dz());
    }
}
