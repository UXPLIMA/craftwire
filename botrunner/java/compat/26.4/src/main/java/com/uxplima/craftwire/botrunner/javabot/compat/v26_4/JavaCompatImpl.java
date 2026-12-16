package com.uxplima.craftwire.botrunner.javabot.compat.v26_4;

import com.uxplima.craftwire.botrunner.javabot.JavaCompat;
import com.uxplima.craftwire.botrunner.javabot.net.Wire;
import com.uxplima.craftwire.botrunner.javabot.session.JavaSession;
import com.uxplima.craftwire.botrunner.javabot.session.LoginFlow;
import java.time.Instant;
import java.util.ArrayList;
import java.util.BitSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.LastSeenMessages;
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
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundPunchPacket;
import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagNetworkSerialization;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.block.entity.SignTextSlot;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;

/**
 * The Java bot in Minecraft 26.4 shapes: the 26.3 packets (records, Optional chat fields, SignTextSlot, a teleport
 * confirmation with the position, the punch packet in place of the swing packet, sent for the main hand only), the
 * 26.4 login ({@link JavaLogin}), and one fluid per kind (no flowing variants).
 */
public final class JavaCompatImpl implements JavaCompat {
    @Override
    public int chunkX(ClientboundLevelChunkWithLightPacket p) {
        return p.x();
    }

    @Override
    public int chunkZ(ClientboundLevelChunkWithLightPacket p) {
        return p.z();
    }

    @Override
    public ClientboundLevelChunkPacketData chunkData(ClientboundLevelChunkWithLightPacket p) {
        return p.chunkData();
    }

    @Override
    public List<Integer> removedEntities(ClientboundRemoveEntitiesPacket p) {
        return new ArrayList<>(p.entityIds());
    }

    @Override
    public double[] movedTo(ClientboundMoveEntityPacket p, double x, double y, double z) {
        if (!p.hasPosition()) return null;
        VecDeltaCodec codec = new VecDeltaCodec();
        codec.setBase(new Vec3(x, y, z));
        Vec3 v = p.getPositionDelta().decode(codec).endPosition();
        return new double[] {v.x, v.y, v.z};
    }

    @Override
    public double[] syncPosition(ClientboundEntityPositionSyncPacket p) {
        Vec3 v = p.position().endPosition();
        return new double[] {v.x, v.y, v.z};
    }

    @Override
    public SignEditor signEditor(ClientboundOpenSignEditorPacket p) {
        return new SignEditor(p.pos(), p.slot() == SignTextSlot.FRONT);
    }

    @Override
    public Component chatContent(ClientboundPlayerChatPacket p) {
        return p.unsignedContent().orElseGet(() -> Component.literal(p.body().content()));
    }

    @Override
    public Packet<ServerGamePacketListener> signUpdate(BlockPos pos, boolean front, List<String> lines) {
        return new ServerboundSignUpdatePacket(pos, List.copyOf(lines), front ? SignTextSlot.FRONT : SignTextSlot.BACK);
    }

    @Override
    public Packet<ServerGamePacketListener> acceptTeleport(int id, double x, double y, double z, float yaw, float pitch) {
        return new ServerboundAcceptTeleportationPacket(id, x, y, z, yaw, pitch);
    }

    @Override
    public Packet<ServerGamePacketListener> chat(String message, Instant time, long salt) {
        LastSeenMessages.Update none = new LastSeenMessages.Update(0, new BitSet(), LastSeenMessages.Update.IGNORE_CHECKSUM);
        return new ServerboundChatPacket(message, time, salt, Optional.empty(), none);
    }

    @Override
    public List<Packet<ServerGamePacketListener>> swing(boolean mainHand) {
        return mainHand ? List.of(ServerboundPunchPacket.INSTANCE) : List.of();
    }

    @Override
    public float[] syncRotation(ClientboundEntityPositionSyncPacket p) {
        return p.hasRotation() ? new float[] {p.yRot(), p.xRot()} : null;
    }

    @Override
    public Map<ResourceKey<? extends Registry<?>>, TagNetworkSerialization.NetworkPayload> tags(ClientboundUpdateTagsPacket p) {
        return p.tags();
    }

    @Override
    public ContextMap slotDisplayContext(RegistryAccess access) {
        ContextMap.Builder b = ContextMap.builder();
        if (access != null) b.set(SlotDisplayContext.REGISTRIES, access);
        return b.buildAndValidate(SlotDisplayContext.CONTEXT);
    }

    @Override
    public boolean isLava(FluidState fluid) {
        return fluid.getType() == Fluids.LAVA;
    }

    @Override
    public boolean isWater(FluidState fluid) {
        return fluid.getType() == Fluids.WATER;
    }

    @Override
    public LoginFlow login(Wire wire, JavaSession.Identity identity, Executor blocking) {
        return new JavaLogin(wire, identity, blocking);
    }
}
