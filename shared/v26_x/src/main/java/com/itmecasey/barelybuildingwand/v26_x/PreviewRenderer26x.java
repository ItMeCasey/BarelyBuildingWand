package com.itmecasey.barelybuildingwand.v26_x;

import com.itmecasey.barelybuildingwand.client.PreviewBoxTracker;
import com.itmecasey.barelybuildingwand.client.PreviewRendererCommon;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.List;

public final class PreviewRenderer26x {

    private PreviewRenderer26x() {}

    public static void render(PoseStack poseStack, Camera camera) {
        List<PreviewBoxTracker.PreviewBox> boxes = PreviewBoxTracker.snapshot();
        if (boxes.isEmpty()) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }

        Vec3 camPos = camera.position();
        poseStack.pushPose();
        poseStack.translate(-camPos.x, -camPos.y, -camPos.z);
        Matrix4f mat = poseStack.last().pose();

        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer lineBuffer = bufferSource.getBuffer(RenderTypes.lines());

        for (PreviewBoxTracker.PreviewBox box : boxes) {
            PreviewRendererCommon.emitBlockBox(box.x(), box.y(), box.z(), box.rgb(), 0.85f,
                (x1, y1, z1, x2, y2, z2, nx, ny, nz, r, g, b, a) -> {
                    lineBuffer.addVertex(mat, x1, y1, z1).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(2.0f);
                    lineBuffer.addVertex(mat, x2, y2, z2).setColor(r, g, b, a).setNormal(nx, ny, nz).setLineWidth(2.0f);
                });
        }

        bufferSource.endBatch(RenderTypes.lines());
        poseStack.popPose();
    }
}
