package com.uxplima.craftwire.fabric;

import com.uxplima.craftwire.fabric.compat.ClientCompat;
import com.uxplima.craftwire.fabric.video.Recorder;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

final class Indicator {
    private Indicator() {}

    static void register(CraftwireAgent agent) {
        ClientCompat.get().addHudElement(Identifier.fromNamespaceAndPath("craftwire", "indicator"), graphics -> {
            if (!agent.isConnected() || agent.isCaptureInProgress() || Recorder.INSTANCE.isActive()) return;
            Minecraft mc = Minecraft.getInstance();
            boolean paused = agent.dispatcher().isPaused();
            graphics.text(mc.font, paused ? "⏸ Craftwire paused (F8)" : "⚡ Craftwire connected", 4, 4,
                    paused ? 0xFFFFAA00 : 0xFF55FF55, true);
        });
    }
}
