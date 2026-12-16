package com.uxplima.craftwire.fabric.compat.v26_3.mixin;

import com.uxplima.craftwire.fabric.CaptureOptions;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Command feedback ("Teleported …") must not end up in HUD screenshots taken with chat:false. */
@Mixin(Hud.class)
public abstract class HudChatMixin {
    @Inject(method = "extractChat", at = @At("HEAD"), cancellable = true)
    private void craftwire$hideChat(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        if (CaptureOptions.hideChat) ci.cancel();
    }
}
