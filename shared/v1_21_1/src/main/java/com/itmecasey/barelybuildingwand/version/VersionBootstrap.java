package com.itmecasey.barelybuildingwand.version;

import com.itmecasey.barelybuildingwand.platform.VersionBridge;
import com.itmecasey.barelybuildingwand.v1_21_1.PreviewRenderer1211;
import com.itmecasey.barelybuildingwand.v1_21_1.VersionBridge1211;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;

public final class VersionBootstrap {
    private VersionBootstrap() {}

    public static void init() {
        VersionBridge.Holder.set(new VersionBridge1211());
    }

    public static void renderPreview(PoseStack poseStack, Camera camera) {
        PreviewRenderer1211.render(poseStack, camera);
    }
}
