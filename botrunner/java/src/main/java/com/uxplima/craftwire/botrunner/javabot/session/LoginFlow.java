package com.uxplima.craftwire.botrunner.javabot.session;

import net.minecraft.network.protocol.Packet;

/**
 * The login phase of one connection in its version's shape (key exchange, encryption, compression), from
 * JavaCompat#login. Netty event loop of that connection.
 */
public interface LoginFlow {
    /** Handles a login packet; true once the login is done and both directions speak the configuration protocol. */
    boolean packet(Packet<?> packet);
}
