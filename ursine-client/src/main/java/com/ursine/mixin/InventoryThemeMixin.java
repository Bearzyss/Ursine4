package com.ursine.mixin;

import com.ursine.Features;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.screen.slot.Slot;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({InventoryScreen.class, GenericContainerScreen.class})
public class InventoryThemeMixin {
    @Inject(method = "drawBackground", at = @At("HEAD"), cancellable = true)
    private void ursine$background(DrawContext c, float delta, int mouseX, int mouseY, CallbackInfo ci) {
        HandledScreen<?> screen = (HandledScreen<?>) (Object) this;
        HandledScreenAccessor a = (HandledScreenAccessor) this;
        int x = a.ursine$x(), y = a.ursine$y();
        Features.box(c, x, y, a.ursine$width(), a.ursine$height());
        c.drawBorder(x, y, a.ursine$width(), a.ursine$height(), 0xFFE8552D);
        for (Slot s : screen.getScreenHandler().slots) {
            c.fill(x + s.x - 1, y + s.y - 1, x + s.x + 17, y + s.y + 17, 0xFF2A2630);
        }
        if ((Object) this instanceof InventoryScreen) {
            c.fill(x + 26, y + 8, x + 75, y + 78, 0xFF08070C);
            InventoryScreen.drawEntity(c, x + 26, y + 8, x + 75, y + 78, 30, 0.0625f,
                    mouseX, mouseY, MinecraftClient.getInstance().player);
        }
        ci.cancel();
    }
}
