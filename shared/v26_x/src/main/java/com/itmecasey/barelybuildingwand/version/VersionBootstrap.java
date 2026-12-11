package com.itmecasey.barelybuildingwand.version;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.v26_x.PreviewRenderer26x;
import com.itmecasey.barelybuildingwand.v26_x.VersionBridge26x;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge26x());
    }

    public static void renderPreview(PoseStack poseStack, Camera camera) {
        PreviewRenderer26x.render(poseStack, camera);
    }
}
