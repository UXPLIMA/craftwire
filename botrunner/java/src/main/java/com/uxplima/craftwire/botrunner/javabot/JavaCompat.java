package com.uxplima.craftwire.botrunner.javabot;

import com.uxplima.craftwire.botrunner.javabot.net.Wire;
import com.uxplima.craftwire.botrunner.javabot.session.JavaSession;
import com.uxplima.craftwire.botrunner.javabot.session.LoginFlow;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.ServiceLoader;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundUpdateTagsPacket;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundLevelChunkPacketData;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundOpenSignEditorPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ServerGamePacketListener;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.level.material.FluidState;

/**
 * What changed shape between the supported versions: packets (records replacing classes, Optional fields,
 * SignTextSlot, the swing packet's removal), the login's key exchange, and a few game classes. One implementation per version lives in javabot-compat-<mc>.jar; the
 * version's class loader carries exactly one, so ServiceLoader finds the right one.
 */
public interface JavaCompat {
    record SignEditor(BlockPos pos, boolean front) {}

    static JavaCompat load() {
        return ServiceLoader.load(JavaCompat.class, JavaCompat.class.getClassLoader()).findFirst()
                .orElseThrow(() -> new IllegalStateException("no javabot compat jar for this version"));
    }

    int chunkX(ClientboundLevelChunkWithLightPacket p);

    int chunkZ(ClientboundLevelChunkWithLightPacket p);

    ClientboundLevelChunkPacketData chunkData(ClientboundLevelChunkWithLightPacket p);

    List<Integer> removedEntities(ClientboundRemoveEntitiesPacket p);

    /** Where a relative move takes an entity that was at x, y, z; null when the packet only rotates. */
    double[] movedTo(ClientboundMoveEntityPacket p, double x, double y, double z);

    /** The absolute position x, y, z of a position sync. */
    double[] syncPosition(ClientboundEntityPositionSyncPacket p);

    /** The yaw and pitch of a position sync; null when it carries no rotation. */
    float[] syncRotation(ClientboundEntityPositionSyncPacket p);

    SignEditor signEditor(ClientboundOpenSignEditorPacket p);

    /** What the chat line shows: the unsigned content when the server sent one, else the signed body. */
    Component chatContent(ClientboundPlayerChatPacket p);

    Packet<ServerGamePacketListener> signUpdate(BlockPos pos, boolean front, List<String> lines);

    /** Confirms a server teleport; from 26.3 the confirmation carries the position the client ended up at. */
    Packet<ServerGamePacketListener> acceptTeleport(int id, double x, double y, double z, float yaw, float pitch);

    /** An unsigned chat message (offline servers, or enforce-secure-profile=false). */
    Packet<ServerGamePacketListener> chat(String message, Instant time, long salt);

    /** The arm swing of an attack or a use; empty where the version has no packet for it. */
    List<Packet<ServerGamePacketListener>> swing(boolean mainHand);

    /** The tags of an update-tags packet, by registry. */
    Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags(ClientboundUpdateTagsPacket p);

    /** The context recipe displays resolve their items in; `access` (the synced registries) may be null. */
    ContextMap slotDisplayContext(RegistryAccess access);

    boolean isLava(FluidState fluid);

    boolean isWater(FluidState fluid);

    /** The login of one connection, on its event loop; `blocking` runs the session-server join of online mode. */
    LoginFlow login(Wire wire, JavaSession.Identity identity, Executor blocking);
}
