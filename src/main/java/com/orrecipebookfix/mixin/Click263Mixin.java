package com.orrecipebookfix.mixin;

import com.orrecipebookfix.PickupHooks;
import java.util.Set;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;

@Mixin(AbstractContainerScreen.class)
abstract class Click263Mixin {
	@Shadow @Final protected Set<Slot> quickCraftSlots;
	@Shadow private int quickCraftingType;
	@Shadow protected abstract void slotClicked(Slot target, int index, int button, ContainerInput input);

	@Inject(method = "quickCraftToSlots", at = @At("HEAD"), cancellable = true)
	private void orfix$singleInventoryDrop(CallbackInfo ci) {
		if (quickCraftSlots.size() != 1) return;
		var target = quickCraftSlots.iterator().next();
		Slot slot = target;
		if (!((PickupHooks) this).orfix$singleDrop(slot, quickCraftingType)) return;
		slotClicked(target, slot.index, quickCraftingType, ContainerInput.PICKUP);
		ci.cancel();
	}

	// Arm only after the real screen click passes any slot lock.
	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;handleContainerInput(IIILnet/minecraft/world/inventory/ContainerInput;Lnet/minecraft/world/entity/player/Player;)V"))
	private void orfix$observeClick(Slot target, int index, int button, ContainerInput input, CallbackInfo ci) {
		((PickupHooks) this).orfix$beforeClick(target == null ? null : target, button, input);
	}

	@Inject(method = "extractSlot", at = @At("HEAD"), cancellable = true)
	private void orfix$drawSlot(GuiGraphicsExtractor graphics, Slot slot, int x, int y, CallbackInfo ci) {
		if (((PickupHooks) this).orfix$hideDuplicate(slot)) ci.cancel();
	}

	@Inject(method = "slotClicked(Lnet/minecraft/world/inventory/Slot;IILnet/minecraft/world/inventory/ContainerInput;)V", at = @At("RETURN"))
	private void orfix$observeResult(CallbackInfo ci) {
		((PickupHooks) this).orfix$afterClick();
	}
}
