package com.itmecasey.barelybuildingwand.core;

/**
 * Pure-Java representation of a block face normal and its two planar tangent axes.
 */
public enum FaceAxis {
    DOWN(0, -1, 0, 1, 0, 0, 0, 0, 1),
    UP(0, 1, 0, 1, 0, 0, 0, 0, 1),
    NORTH(0, 0, -1, 1, 0, 0, 0, 1, 0),
    SOUTH(0, 0, 1, 1, 0, 0, 0, 1, 0),
    WEST(-1, 0, 0, 0, 0, 1, 0, 1, 0),
    EAST(1, 0, 0, 0, 0, 1, 0, 1, 0);

    private final int dx;
    private final int dy;
    private final int dz;
    private final int ux;
    private final int uy;
    private final int uz;
    private final int vx;
    private final int vy;
    private final int vz;

    FaceAxis(int dx, int dy, int dz, int ux, int uy, int uz, int vx, int vy, int vz) {
        this.dx = dx;
        this.dy = dy;
        this.dz = dz;
        this.ux = ux;
        this.uy = uy;
        this.uz = uz;
        this.vx = vx;
        this.vy = vy;
        this.vz = vz;
    }

    public int dx() { return dx; }
    public int dy() { return dy; }
    public int dz() { return dz; }

    public int ux() { return ux; }
    public int uy() { return uy; }
    public int uz() { return uz; }

    public int vx() { return vx; }
    public int vy() { return vy; }
    public int vz() { return vz; }
}
