package com.ursine.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.GenericContainerScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.text.Text;
import net.minecraft.client.gui.DrawContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Light labels, since the vanilla dark grey is unreadable on the dark panel. */
@Mixin({HandledScreen.class, InventoryScreen.class})
public class InventoryTextMixin {
    @Inject(method = "drawForeground", at = @At("HEAD"), cancellable = true)
    private void ursine$labels(DrawContext c, int mouseX, int mouseY, CallbackInfo ci) {
        boolean chest = (Object) this instanceof GenericContainerScreen;
        if (!chest && !((Object) this instanceof InventoryScreen)) return;
        HandledScreenAccessor a = (HandledScreenAccessor) this;
        var font = MinecraftClient.getInstance().textRenderer;
        Text title = ((HandledScreen<?>) (Object) this).getTitle();
        c.drawTextWithShadow(font, title, a.ursine$titleX(), a.ursine$titleY(), 0xFFE8552D);
        if (chest) c.drawTextWithShadow(font, Text.translatable("container.inventory"), 8, a.ursine$inventoryY(), 0xFFFFFFFF);
        ci.cancel();
    }
}
