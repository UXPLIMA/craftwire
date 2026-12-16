package com.uxplima.craftwire.fabric.compat.v26_4.mixin;

import com.mojang.blaze3d.platform.Window;
import org.lwjgl.sdl.SDLVideo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * From 26.4 the game shows its window itself once it is set up (Window#show calls SDL_ShowWindow), which would undo
 * the SDL_WINDOW_HIDDEN of HiddenWindowMixin: a hidden client (-Dcraftwire.hidden=true) skips that call.
 */
@Mixin(Window.class)
public abstract class HiddenShowMixin {
    @Redirect(method = "show", at = @At(value = "INVOKE", target = "Lorg/lwjgl/sdl/SDLVideo;SDL_ShowWindow(J)Z"))
    private boolean craftwire$stayHidden(long window) {
        return Boolean.getBoolean("craftwire.hidden") || SDLVideo.SDL_ShowWindow(window);
    }
}
