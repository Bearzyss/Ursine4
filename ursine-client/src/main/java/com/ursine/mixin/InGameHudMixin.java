package com.ursine.mixin;

import com.ursine.Features;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "render", at = @At("TAIL"))
    private void ursine$hud(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        Features.renderHud(context);
    }

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void ursine$crosshair(DrawContext c, RenderTickCounter counter, CallbackInfo ci) {
        var options = net.minecraft.client.MinecraftClient.getInstance().options;
        if (Features.on("Crosshair") && options.getPerspective().isFirstPerson()) {
            com.ursine.Extras.crosshair(c);
            ci.cancel();
        }
    }

    /** Repaints the hotbar frames; vanilla still draws the items. */
    @Redirect(method = "renderHotbar", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/DrawContext;drawGuiTexture(Lnet/minecraft/util/Identifier;IIII)V"))
    private void ursine$hotbar(DrawContext c, Identifier id, int x, int y, int w, int h) {
        String path = id.getPath();
        if (path.equals("hud/hotbar")) {
            c.fill(x, y, x + w, y + h, 0xC0101018);
            c.fill(x, y + h - 1, x + w, y + h, 0xFFE8552D);
            for (int i = 1; i < 9; i++) c.fill(x + i * 20, y + 3, x + i * 20 + 1, y + h - 3, 0x50E8552D);
        } else if (path.equals("hud/hotbar_selection")) {
            c.drawBorder(x + 1, y + 1, w - 2, h - 1, 0xFFE8552D);
            c.drawBorder(x + 2, y + 2, w - 4, h - 3, 0xFFFF8A2A);
        } else if (path.startsWith("hud/hotbar_offhand")) {
            c.fill(x + (path.endsWith("left") ? 0 : 7), y + 1, x + (path.endsWith("left") ? 22 : 29), y + 23, 0xC0101018);
        } else {
            c.drawGuiTexture(id, x, y, w, h);
        }
    }
}
