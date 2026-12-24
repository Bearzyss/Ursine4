package com.ursine.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(HandledScreen.class)
public interface HandledScreenAccessor {
    @Accessor("x") int ursine$x();
    @Accessor("y") int ursine$y();
    @Accessor("backgroundWidth") int ursine$width();
    @Accessor("backgroundHeight") int ursine$height();
    @Accessor("titleX") int ursine$titleX();
    @Accessor("titleY") int ursine$titleY();
    @Accessor("playerInventoryTitleY") int ursine$inventoryY();
}
