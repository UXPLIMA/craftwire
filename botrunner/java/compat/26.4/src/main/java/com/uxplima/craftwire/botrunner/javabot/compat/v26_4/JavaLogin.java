package com.uxplima.craftwire.botrunner.javabot.compat.v26_4;

import com.uxplima.craftwire.botrunner.javabot.net.Wire;
import com.uxplima.craftwire.botrunner.javabot.session.JavaSession;
import com.uxplima.craftwire.botrunner.javabot.session.LoginFlow;
import com.uxplima.craftwire.botrunner.javabot.session.SessionServer;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.crypto.Cipher;
import net.minecraft.SharedConstants;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.login.ClientboundApplyOptionsPacket;
import net.minecraft.network.protocol.login.ClientboundKeyPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ClientboundSetupCompressionPacket;
import net.minecraft.network.protocol.login.ConnectionOptionsPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.network.protocol.login.ServerboundOptionsAppliedPacket;
import net.minecraft.util.crypto.CryptException;
import net.minecraft.util.crypto.PublicPeerInfo;
import net.minecraft.util.crypto.SessionKeyExchange;
import net.minecraft.util.crypto.SessionKeys;
import net.minecraft.util.crypto.StreamCryptoUtils;

/**
 * The Minecraft 26.4 login, as ClientHandshakePacketListenerImpl walks it: online mode answers ClientboundKeyPacket
 * with a key of its own and the integrity digest, joins on the session server with the keys' authentication digest,
 * and turns encryption on when ClientboundApplyOptionsPacket asks. ClientboundSetupCompressionPacket only announces
 * the threshold; compression starts with the options of ClientboundLoginFinishedPacket. Each option switches the
 * inbound side before the acknowledgement goes out and the outbound side after it. Netty event loop of the connection.
 */
final class JavaLogin implements LoginFlow {
    private final Wire wire;
    private final JavaSession.Identity identity;
    private final Executor blocking;
    private int compressionThreshold = -1;
    private SessionKeys keys;
    private StreamCryptoUtils.IVPair ivs;

    JavaLogin(Wire wire, JavaSession.Identity identity, Executor blocking) {
        this.wire = wire;
        this.identity = identity;
        this.blocking = blocking;
    }

    @Override
    public boolean packet(Packet<?> packet) {
        switch (packet) {
            case ClientboundKeyPacket k -> key(k);
            case ClientboundSetupCompressionPacket c -> compressionThreshold = c.compressionThreshold();
            case ClientboundApplyOptionsPacket o -> apply(o.options(), ServerboundOptionsAppliedPacket.INSTANCE);
            case ClientboundLoginFinishedPacket f -> {
                wire.inbound(ConfigurationProtocols.CLIENTBOUND);
                apply(f.options(), ServerboundLoginAcknowledgedPacket.INSTANCE);
                wire.outbound(ConfigurationProtocols.SERVERBOUND);
                return true;
            }
            default -> { }
        }
        return false;
    }

    /** Online mode: the key exchange and the session join off the event loop, then the answer on it. */
    private void key(ClientboundKeyPacket k) {
        if (identity.accessToken() == null) {
            wire.close("the server is in online mode; spawn with a signed-in account (account) or use an offline-mode server");
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                SessionKeyExchange exchange = SessionKeyExchange.createClientSide(identity.name(), SharedConstants.getProtocolVersion(),
                        k.salt(), k.shouldAuthenticate());
                SessionKeys session = exchange.createSessionKeys(new PublicPeerInfo(k.serverKey(), k.serverId()));
                byte[] digest = session.computeIntegrityDigest();
                StreamCryptoUtils.IVPair pair = new StreamCryptoUtils.IVGenerator(digest).generatePair();
                if (k.shouldAuthenticate()) {
                    SessionServer.join(identity.accessToken(), identity.uuid().toString().replace("-", ""),
                            session.computeKeysAuthenticationDigest());
                }
                ServerboundKeyPacket answer = new ServerboundKeyPacket(session.peerInfo(SessionKeyExchange.DEFAULT_CLIENT_SIDE).publicKey(), digest);
                wire.loop().execute(() -> {
                    keys = session;
                    ivs = pair;
                    wire.send(answer);
                });
            } catch (Exception e) {
                wire.close("online login failed: " + e.getMessage());
            }
        }, blocking);
    }

    private void apply(byte options, Packet<?> acknowledgement) {
        boolean encrypt = ConnectionOptionsPacket.isEncryption(options);
        boolean compress = ConnectionOptionsPacket.isCompression(options);
        if (encrypt && keys == null) {
            wire.close("the server turned encryption on before the key exchange");
            return;
        }
        try {
            if (encrypt) {
                wire.inboundCipher(StreamCryptoUtils.getCipher(Cipher.DECRYPT_MODE,
                        keys.inboundStreamKey(SessionKeyExchange.DEFAULT_CLIENT_SIDE), ivs.serverToClient()));
            }
            if (compress) wire.inboundCompression(compressionThreshold);
            wire.send(acknowledgement);
            if (encrypt) {
                wire.outboundCipher(StreamCryptoUtils.getCipher(Cipher.ENCRYPT_MODE,
                        keys.outboundStreamKey(SessionKeyExchange.DEFAULT_CLIENT_SIDE), ivs.clientToServer()));
                keys = null;
            }
            if (compress) wire.outboundCompression(compressionThreshold);
        } catch (CryptException e) {
            wire.close("encryption failed: " + e.getMessage());
        }
    }
}
