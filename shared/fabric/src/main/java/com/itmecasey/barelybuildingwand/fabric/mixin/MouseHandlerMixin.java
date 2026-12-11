package com.itmecasey.barelybuildingwand.fabric.mixin;

import com.itmecasey.barelybuildingwand.client.WandKeybinds;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void barelybuildingwand$onScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (WandKeybinds.onMouseScroll(vertical)) {
            ci.cancel();
        }
    }
}
