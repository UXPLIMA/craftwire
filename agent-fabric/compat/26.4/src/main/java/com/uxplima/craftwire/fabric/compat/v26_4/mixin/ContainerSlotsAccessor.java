package com.uxplima.craftwire.fabric.compat.v26_4.mixin;

import java.util.List;
import net.minecraft.client.gui.components.inventory.SlotGroup;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** From 26.4 a container screen draws and clicks its slots through SlotWidgets, grouped in SlotGroups. */
@Mixin(AbstractContainerScreen.class)
public interface ContainerSlotsAccessor {
    @Accessor("slotGroups") List<SlotGroup> craftwire$slotGroups();
    @Invoker("getHoveredSlot") SlotWidget craftwire$hoveredSlot();
    @Invoker("slotClicked") void craftwire$slotClicked(SlotWidget widget, int slotId, int button, ContainerInput input);
}
