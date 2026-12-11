package com.itmecasey.barelybuildingwand.version;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.v26_4.PreviewRenderer264;
import com.itmecasey.barelybuildingwand.v26_4.VersionBridge264;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge264());
    }

    public static void renderPreview(PoseStack poseStack, Camera camera) {
        PreviewRenderer264.render(poseStack, camera);
    }
}
