package com.orrecipebookfix;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.ContainerInput;

/** Common decisions used by the slot-based and widget-based inventory screens. */
public interface PickupHooks {
	boolean orfix$singleDrop(Slot slot, int type);
	void orfix$beforeClick(Slot slot, int button, ContainerInput input);
	void orfix$afterClick();
	boolean orfix$hideDuplicate(Slot slot);
}
