package com.ursine.mixin;

import com.ursine.UrsineMenu;
import com.ursine.UrsineServers;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Swaps the vanilla title screen for the Ursine menu. */
@Mixin(MinecraftClient.class)
public abstract class MinecraftClientMixin {
    @Shadow public ClientWorld world;
    @Shadow public abstract void setScreen(Screen screen);

    @Inject(method = "tick", at = @At("TAIL"))
    private void ursine$tick(CallbackInfo ci) {
        com.ursine.Extras.tick();
    }

    @Inject(method = "setScreen", at = @At("HEAD"), cancellable = true)
    private void ursine$menu(Screen screen, CallbackInfo ci) {
        if (screen instanceof TitleScreen || (screen == null && world == null)) {
            setScreen(new UrsineMenu());
            ci.cancel();
        } else if (screen != null && screen.getClass() == MultiplayerScreen.class) {
            setScreen(new UrsineServers());
            ci.cancel();
        }
    }
}
