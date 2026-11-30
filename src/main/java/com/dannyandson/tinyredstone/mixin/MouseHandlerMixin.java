package com.dannyandson.tinyredstone.mixin;

import com.dannyandson.tinyredstone.ClientBinding;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {

    @Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true)
    private void onScroll(long window, double horizontalScroll, double verticalScroll, CallbackInfo ci) {
        if (ClientBinding.onMouseScroll(verticalScroll)) {
            ci.cancel();
        }
    }
}
