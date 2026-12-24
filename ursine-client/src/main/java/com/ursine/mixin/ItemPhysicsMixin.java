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
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.RotationAxis;
import org.joml.Quaternionf;

/** Items on the ground lie flat instead of bobbing and spinning. */
@Mixin(ItemEntityRenderer.class)
public class ItemPhysicsMixin {
    private static final String RENDER = "render(Lnet/minecraft/entity/ItemEntity;FFLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Redirect(method = RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;translate(FFF)V"))
    private void ursine$bob(MatrixStack m, float x, float y, float z, ItemEntity item) {
        m.translate(x, Features.on("Item Physics") && item.isOnGround() ? 0.03f : y, z);
    }

    @Redirect(method = RENDER, require = 0, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/util/math/MatrixStack;multiply(Lorg/joml/Quaternionf;)V"))
    private void ursine$spin(MatrixStack m, Quaternionf spin, ItemEntity item) {
        m.multiply(Features.on("Item Physics") && item.isOnGround()
                ? RotationAxis.POSITIVE_X.rotationDegrees(90) : spin);
    }
}
