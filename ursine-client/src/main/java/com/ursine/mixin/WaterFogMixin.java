package com.ursine.mixin;

import com.ursine.Extras;
import com.ursine.Features;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;

@Mixin(BackgroundRenderer.class)
public class WaterFogMixin {
    @Inject(method = "applyFog", at = @At("TAIL"))
    private static void ursine$water(Camera camera, BackgroundRenderer.FogType type, float distance,
            boolean thick, float delta, CallbackInfo ci) {
        if (Features.on("Clear Water") && camera.getSubmersionType() == CameraSubmersionType.WATER) {
            RenderSystem.setShaderFogStart(-8f);
            RenderSystem.setShaderFogEnd(250f);
        }
    }
}
