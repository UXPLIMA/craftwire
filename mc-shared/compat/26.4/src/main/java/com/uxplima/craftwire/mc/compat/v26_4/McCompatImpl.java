package com.uxplima.craftwire.mc.compat.v26_4;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.uxplima.craftwire.mc.McCompat;
import java.util.Optional;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.world.level.block.state.BlockState;

/** Minecraft 26.4: Component#visit became visitUnbounded and the block parser takes a HolderGetter. */
public final class McCompatImpl implements McCompat {
    @Override
    public <T> Optional<T> visit(Component component, FormattedText.StyledContentConsumer<T> consumer, Style style) {
        return component.visitUnbounded(consumer, style);
    }

    @Override
    public BlockState parseBlock(String spec) throws CommandSyntaxException {
        return BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK, spec, false).blockState();
    }
}
