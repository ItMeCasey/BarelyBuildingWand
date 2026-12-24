package com.itmecasey.barelybuildingwand.forge;

import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.PreviewRendererCommon;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

import java.util.List;

/** The outlines on Forge 26.1.2, drawn with vanilla {@link Gizmos}. */
public final class ForgeOutlines {

    private ForgeOutlines() {}

    public static void render(Camera camera) {
        List<PreviewBoxTracker.PreviewBox> boxes = PreviewBoxTracker.snapshot();
        if (boxes.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        for (PreviewBoxTracker.PreviewBox box : boxes) {
            int argb = 0xD9000000 | (box.rgb() & 0x00FFFFFF);
            PreviewRendererCommon.emitBlockBox(box.x(), box.y(), box.z(), box.rgb(), 0.85f,
                (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) ->
                    Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), argb, 2.0f));
        }
    }
}
