package com.itmecasey.barelybuildingwand.version;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.v26_2.PreviewRenderer262;
import com.itmecasey.barelybuildingwand.v26_2.VersionBridge262;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge262());
    }

    public static void renderPreview(PoseStack poseStack, Camera camera) {
        PreviewRenderer262.render(poseStack, camera);
    }
}
