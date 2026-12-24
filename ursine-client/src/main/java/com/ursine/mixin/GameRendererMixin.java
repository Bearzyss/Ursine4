package com.ursine.mixin;

import com.ursine.Extras;
import com.ursine.Features;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void ursine$zoom(Camera camera, float delta, boolean changing, CallbackInfoReturnable<Double> cir) {
        if (Extras.zooming()) cir.setReturnValue(cir.getReturnValue() / 4);
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void ursine$tilt(MatrixStack matrices, float delta, CallbackInfo ci) {
        if (Features.on("No Hurt Tilt")) ci.cancel();
    }
}
