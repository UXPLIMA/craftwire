package com.uxplima.craftwire.mc;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.uxplima.craftwire.core.VersionOrder;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Properties;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.state.BlockState;

/**
 * What differs between the supported Minecraft versions in the code shared by the plugin bot, the Java protocol bot
 * and the Fabric client. Each version's implementation lives in mc-shared/compat/<mc> and is compiled into that
 * version's compat project of every loader; the newest one not newer than the running game is used.
 */
public interface McCompat {
    /** Walks the component's text runs with their styles until the consumer returns a value (Component#visit). */
    <T> Optional<T> visit(Component component, FormattedText.StyledContentConsumer<T> consumer, Style style);

    /** Parses a block state such as "minecraft:oak_stairs[facing=east]", without block entity data. */
    BlockState parseBlock(String spec) throws CommandSyntaxException;

    static McCompat get() {
        return Holder.INSTANCE;
    }

    final class Holder {
        private static final McCompat INSTANCE = load(select());

        private Holder() {}

        private static String select() {
            List<String> supported = supported();
            // The Java bot runner's version class loader carries exactly one version's compat jar.
            if (supported.size() == 1) return supported.get(0);
            return VersionOrder.select(SharedConstants.getCurrentVersion().name(), supported);
        }

        private static McCompat load(String version) {
            String name = "com.uxplima.craftwire.mc.compat.v" + version.replace('.', '_') + ".McCompatImpl";
            try {
                return (McCompat) Class.forName(name, true, McCompat.class.getClassLoader()).getDeclaredConstructor().newInstance();
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Craftwire: no shared game code for Minecraft " + version, e);
            }
        }

        private static List<String> supported() {
            Properties p = new Properties();
            try (InputStream in = McCompat.class.getResourceAsStream("/craftwire-compat.properties")) {
                if (in == null) throw new IllegalStateException("craftwire-compat.properties missing next to the shared game code");
                p.load(in);
            } catch (IOException e) {
                throw new IllegalStateException(e);
            }
            return Arrays.stream(p.getProperty("versions").split(",")).map(String::trim).toList();
        }
    }
}
