package com.ursine.mixin;

import com.ursine.Extras;
import com.ursine.Features;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.network.packet.s2c.play.EntityStatusS2CPacket;

@Mixin(ClientPlayNetworkHandler.class)
public class TotemMixin {
    @Inject(method = "onEntityStatus", at = @At("TAIL"))
    private void ursine$totem(EntityStatusS2CPacket packet, CallbackInfo ci) {
        if (packet.getStatus() == 35) Extras.totem();
    }
}
