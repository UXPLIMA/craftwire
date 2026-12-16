package com.uxplima.craftwire.botrunner.javabot.compat.v26_3;

import com.uxplima.craftwire.botrunner.javabot.net.Wire;
import com.uxplima.craftwire.botrunner.javabot.session.JavaSession;
import com.uxplima.craftwire.botrunner.javabot.session.LoginFlow;
import com.uxplima.craftwire.botrunner.javabot.session.SessionServer;
import java.math.BigInteger;
import java.security.PublicKey;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import javax.crypto.Cipher;
import javax.crypto.SecretKey;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.configuration.ConfigurationProtocols;
import net.minecraft.network.protocol.login.ClientboundHelloPacket;
import net.minecraft.network.protocol.login.ClientboundLoginCompressionPacket;
import net.minecraft.network.protocol.login.ClientboundLoginFinishedPacket;
import net.minecraft.network.protocol.login.ServerboundKeyPacket;
import net.minecraft.network.protocol.login.ServerboundLoginAcknowledgedPacket;
import net.minecraft.util.Crypt;
import net.minecraft.util.CryptException;

/**
 * The Minecraft 26.3 login: offline, or online with the RSA hello, the session join and AES/CFB8 with the shared secret
 * from the key packet on; compression starts with ClientboundLoginCompressionPacket. Netty event loop of the connection.
 */
final class JavaLogin implements LoginFlow {
    private final Wire wire;
    private final JavaSession.Identity identity;
    private final Executor blocking;

    JavaLogin(Wire wire, JavaSession.Identity identity, Executor blocking) {
        this.wire = wire;
        this.identity = identity;
        this.blocking = blocking;
    }

    @Override
    public boolean packet(Packet<?> packet) {
        switch (packet) {
            case ClientboundHelloPacket h -> encrypt(h);
            case ClientboundLoginCompressionPacket c -> wire.compression(c.getCompressionThreshold());
            case ClientboundLoginFinishedPacket f -> {
                wire.inbound(ConfigurationProtocols.CLIENTBOUND);
                wire.send(ServerboundLoginAcknowledgedPacket.INSTANCE);
                wire.outbound(ConfigurationProtocols.SERVERBOUND);
                return true;
            }
            default -> { }
        }
        return false;
    }

    /** Online mode: join on the session server off the event loop, then answer with the key and switch to AES. */
    private void encrypt(ClientboundHelloPacket h) {
        if (identity.accessToken() == null) {
            wire.close("the server is in online mode; spawn with a signed-in account (account) or use an offline-mode server");
            return;
        }
        CompletableFuture.runAsync(() -> {
            try {
                SecretKey secret = Crypt.generateSecretKey();
                PublicKey key = h.getPublicKey();
                if (h.shouldAuthenticate()) {
                    // Mojang's serverId hash: SHA-1 of server id, shared secret and public key, as a signed hex number.
                    String hash = new BigInteger(Crypt.digestData(h.getServerId(), key, secret)).toString(16);
                    SessionServer.join(identity.accessToken(), identity.uuid().toString().replace("-", ""), hash);
                }
                ServerboundKeyPacket answer = new ServerboundKeyPacket(secret, key, h.getChallenge());
                wire.loop().execute(() -> {
                    wire.send(answer);
                    try {
                        wire.inboundCipher(Crypt.getCipher(Cipher.DECRYPT_MODE, secret));
                        wire.outboundCipher(Crypt.getCipher(Cipher.ENCRYPT_MODE, secret));
                    } catch (CryptException e) {
                        wire.close("encryption failed: " + e.getMessage());
                    }
                });
            } catch (CryptException | RuntimeException e) {
                wire.close("online login failed: " + e.getMessage());
            }
        }, blocking);
    }
}
