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
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;

@Mixin(WorldRenderer.class)
public class BlockOverlayMixin {
    @Inject(method = "drawBlockOutline", at = @At("HEAD"), cancellable = true)
    private void ursine$overlay(MatrixStack matrices, VertexConsumer lines, Entity entity,
            double camX, double camY, double camZ, BlockPos pos, BlockState state, CallbackInfo ci) {
        if (!Features.on("Block Overlay")) return;
        VoxelShape shape = state.getOutlineShape(entity.getWorld(), pos, ShapeContext.of(entity));
        if (shape.isEmpty()) return;
        int color = Extras.COLORS[Features.get("tint", 1)];
        float r = (color >> 16 & 255) / 255f, g = (color >> 8 & 255) / 255f, b = (color & 255) / 255f;
        var box = shape.getBoundingBox().offset(pos.getX() - camX, pos.getY() - camY, pos.getZ() - camZ);
        // two nested boxes make the outline read thicker
        WorldRenderer.drawBox(matrices, lines, box.expand(0.002), r, g, b, 1f);
        WorldRenderer.drawBox(matrices, lines, box.expand(0.008), r, g, b, 1f);
        ci.cancel();
    }
}
