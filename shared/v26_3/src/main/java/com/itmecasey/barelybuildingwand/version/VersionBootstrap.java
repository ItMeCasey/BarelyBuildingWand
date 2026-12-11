package com.itmecasey.barelybuildingwand.version;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.v26_3.PreviewRenderer263;
import com.itmecasey.barelybuildingwand.v26_3.VersionBridge263;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge263());
    }

    public static void renderPreview(PoseStack poseStack, Camera camera) {
        PreviewRenderer263.render(poseStack, camera);
    }
}
