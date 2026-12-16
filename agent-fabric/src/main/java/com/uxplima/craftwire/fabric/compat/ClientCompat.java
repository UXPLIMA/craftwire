package com.uxplima.craftwire.fabric.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.Window;
import com.uxplima.craftwire.fabric.capture.GuiLayer;
import java.nio.ByteBuffer;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.AbstractSignEditScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

/**
 * What differs between the supported Minecraft versions on the client. Each version has its implementation in
 * agent-fabric/compat/<mc> (compiled against that version) and the agent jar carries all of them.
 * Key and button codes live here because the game's constants are inlined at compile time and changed with
 * the switch from GLFW to SDL3 in 26.3.
 */
public interface ClientCompat {
    /** Key code of F8, the pause key. */
    int keyF8();

    /** Button code of the left mouse button, as screens receive it. */
    int mouseButtonLeft();

    /** Moves the system cursor to window pixel coordinates, but only while the window has focus. */
    void warpCursor(Window window, double x, double y);

    /** Whether the game window is shown on screen (false for clients started hidden). */
    boolean windowVisible(Window window);

    /**
     * Starts copying the colour texture of {@code target} to CPU memory without waiting for the GPU (video frames).
     * {@code done} runs on the render thread a frame or two later with the pixels: RGBA, rows bottom-up,
     * width × height × 4 bytes, valid only during the call. Read buffers are pooled until {@link #releaseReadBuffers}.
     */
    void readPixels(RenderTarget target, Consumer<ByteBuffer> done);

    /** Frees the pooled read buffers (end of a recording). Render thread. */
    void releaseReadBuffers();

    /** What {@link #drawGui} found: an open screen, and a tooltip shown on it. */
    record Drawn(boolean screen, boolean tooltip) {}

    /**
     * A reusable offscreen target (colour + depth) of this size; {@code index} 0 or 1 picks one of two targets (a
     * split capture draws two layers whose reads complete later). Recreated when the size changes. Render thread.
     */
    RenderTarget guiCanvas(int width, int height, int index);

    /**
     * Clears {@code canvas} to {@code clearArgb} and draws the open screen's {@code layer} into it: no world, no HUD,
     * no menu background or blur. The main render target is not touched. Render thread.
     */
    Drawn drawGui(GuiLayer layer, RenderTarget canvas, int clearArgb);

    /** Whether the open sign editor edits the front text (26.2 keeps a boolean, 26.3 a SignTextSlot). */
    boolean signFront(AbstractSignEditScreen screen);

    /** Adds a HUD element drawn after the vanilla HUD (Fabric API's HudElement changed shape in 26.4). */
    void addHudElement(Identifier id, Consumer<GuiGraphicsExtractor> extract);

    /** The slot under the mouse in a container screen, or null. Render thread. */
    Slot hoveredSlot(AbstractContainerScreen<?> screen);

    /** Clicks a slot as the player's mouse does; `slot` null with id -999 is a click outside the window. Render thread. */
    void slotClicked(AbstractContainerScreen<?> screen, Slot slot, int slotId, int button, ContainerInput input);

    static ClientCompat get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static final ClientCompat INSTANCE = Versions.load(ClientCompat.class, "ClientCompatImpl");

        private Holder() {}
    }
}
