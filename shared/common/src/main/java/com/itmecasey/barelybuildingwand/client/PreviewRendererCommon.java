package com.itmecasey.barelybuildingwand.client;

/**
 * Emits 12 wireframe edges for a 1x1x1 block preview box.
 */
public final class PreviewRendererCommon {

    @FunctionalInterface
    public interface LineConsumer {
        void line(float x1, float y1, float z1, float x2, float y2, float z2,
                  float nx, float ny, float nz, float r, float g, float b, float a);
    }

    private PreviewRendererCommon() {}

    public static void emitBlockBox(int bx, int by, int bz, int rgb, float alpha, LineConsumer out) {
        float eps = 0.002f;
        float x0 = bx - eps;
        float y0 = by - eps;
        float z0 = bz - eps;
        float x1 = bx + 1.0f + eps;
        float y1 = by + 1.0f + eps;
        float z1 = bz + 1.0f + eps;

        float r = ((rgb >> 16) & 0xFF) / 255.0f;
        float g = ((rgb >> 8) & 0xFF) / 255.0f;
        float b = (rgb & 0xFF) / 255.0f;

        // Bottom 4
        out.line(x0, y0, z0, x1, y0, z0, 1, 0, 0, r, g, b, alpha);
        out.line(x1, y0, z0, x1, y0, z1, 0, 0, 1, r, g, b, alpha);
        out.line(x1, y0, z1, x0, y0, z1, -1, 0, 0, r, g, b, alpha);
        out.line(x0, y0, z1, x0, y0, z0, 0, 0, -1, r, g, b, alpha);

        // Top 4
        out.line(x0, y1, z0, x1, y1, z0, 1, 0, 0, r, g, b, alpha);
        out.line(x1, y1, z0, x1, y1, z1, 0, 0, 1, r, g, b, alpha);
        out.line(x1, y1, z1, x0, y1, z1, -1, 0, 0, r, g, b, alpha);
        out.line(x0, y1, z1, x0, y1, z0, 0, 0, -1, r, g, b, alpha);

        // Vertical 4
        out.line(x0, y0, z0, x0, y1, z0, 0, 1, 0, r, g, b, alpha);
        out.line(x1, y0, z0, x1, y1, z0, 0, 1, 0, r, g, b, alpha);
        out.line(x1, y0, z1, x1, y1, z1, 0, 1, 0, r, g, b, alpha);
        out.line(x0, y0, z1, x0, y1, z1, 0, 1, 0, r, g, b, alpha);
    }
}
