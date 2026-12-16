package com.uxplima.craftwire.fabric.compat.v26_4;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.uxplima.craftwire.fabric.compat.ClientCompat;
import com.uxplima.craftwire.fabric.compat.v26_4.mixin.ContainerSlotsAccessor;
import com.uxplima.craftwire.fabric.compat.v26_4.mixin.SignSideAccessor;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.level.block.entity.SignTextSlot;
import org.lwjgl.sdl.SDLMouse;
import org.lwjgl.sdl.SDLVideo;

/** Minecraft 26.4: SDL3 window and input (SDL scancodes and button numbers). */
public final class ClientCompatImpl implements ClientCompat {
    @Override
    public int keyF8() {
        return InputConstants.KEY_F8;
    }

    @Override
    public int mouseButtonLeft() {
        return InputConstants.MOUSE_BUTTON_LEFT;
    }

    @Override
    public void warpCursor(Window window, double x, double y) {
        // SDL would also move the cursor of an unfocused window; only warp while the user is in the game.
        if (window.isFocused()) SDLMouse.SDL_WarpMouseInWindow(window.handle(), (float) x, (float) y);
    }

    @Override
    public boolean windowVisible(Window window) {
        return (SDLVideo.SDL_GetWindowFlags(window.handle()) & SDLVideo.SDL_WINDOW_HIDDEN) == 0;
    }

    private final FrameReader frames = new FrameReader();

    @Override
    public void readPixels(RenderTarget target, Consumer<ByteBuffer> done) {
        frames.read(target, done);
    }

    @Override
    public void releaseReadBuffers() {
        frames.release();
    }

    private final GuiCanvas gui = new GuiCanvas();

    @Override
    public RenderTarget guiCanvas(int width, int height, int index) {
        return gui.canvas(width, height, index);
    }

    @Override
    public Drawn drawGui(com.uxplima.craftwire.fabric.capture.GuiLayer layer, RenderTarget canvas, int clearArgb) {
        return gui.draw(layer, canvas, clearArgb);
    }

    @Override
    public boolean signFront(AbstractSignEditScreen screen) {
        return ((SignSideAccessor) screen).craftwire$slot() == SignTextSlot.FRONT;
    }

    @Override
    public void addHudElement(Identifier id, Consumer<GuiGraphicsExtractor> extract) {
        HudElementRegistry.addLast(id, graphics -> extract.accept(graphics));
    }

    @Override
    public Slot hoveredSlot(AbstractContainerScreen<?> screen) {
        SlotWidget w = ((ContainerSlotsAccessor) screen).craftwire$hoveredSlot();
        return w == null ? null : w.slot();
    }

    @Override
    public void slotClicked(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input) {
        ContainerSlotsAccessor acc = (ContainerSlotsAccessor) screen;
        acc.craftwire$slotClicked(slot == null ? null : widget(acc, slot), slotId, button, input);
    }

    /** The widget that draws `slot`; null when the screen shows none (the click then goes to the server alone). */
    private static SlotWidget widget(ContainerSlotsAccessor screen, Slot slot) {
        for (SlotGroup g : screen.craftwire$slotGroups()) {
            for (SlotWidget w : g.children()) if (w.slot() == slot) return w;
        }
        return null;
    }
}
