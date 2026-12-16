package com.uxplima.craftwire.fabric.compat.v26_2;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Window;
import com.uxplima.craftwire.fabric.compat.ClientCompat;
import com.uxplima.craftwire.fabric.compat.v26_2.mixin.ContainerSlotsAccessor;
import com.uxplima.craftwire.fabric.compat.v26_2.mixin.SignSideAccessor;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.lwjgl.glfw.GLFW;

/** Minecraft 26.2: GLFW window and input. */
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
        // GLFW ignores this for an unfocused window, so the user's cursor is never moved.
        GLFW.glfwSetCursorPos(window.handle(), x, y);
    }

    @Override
    public boolean windowVisible(Window window) {
        return GLFW.glfwGetWindowAttrib(window.handle(), GLFW.GLFW_VISIBLE) == GLFW.GLFW_TRUE;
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
        return ((SignSideAccessor) screen).craftwire$isFrontText();
    }

    @Override
    public void addHudElement(Identifier id, Consumer<GuiGraphicsExtractor> extract) {
        HudElementRegistry.addLast(id, (graphics, delta) -> extract.accept(graphics));
    }

    @Override
    public Slot hoveredSlot(AbstractContainerScreen<?> screen) {
        return ((ContainerSlotsAccessor) screen).craftwire$hoveredSlot();
    }

    @Override
    public void slotClicked(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input) {
        ((ContainerSlotsAccessor) screen).craftwire$slotClicked(slot, slotId, button, input);
    }
}
