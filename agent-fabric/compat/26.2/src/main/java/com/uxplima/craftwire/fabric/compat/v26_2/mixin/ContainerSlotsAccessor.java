package com.uxplima.craftwire.fabric.compat.v26_2.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The container screen's hovered slot and its slot click, both on Slot (26.4 moved them to SlotWidget). */
@Mixin(AbstractContainerScreen.class)
public interface ContainerSlotsAccessor {
    @Accessor("hoveredSlot") Slot craftwire$hoveredSlot();
    @Invoker("slotClicked") void craftwire$slotClicked(Slot slot, int slotId, int button, ContainerInput input);
}
