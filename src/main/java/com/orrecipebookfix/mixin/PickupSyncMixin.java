package com.orrecipebookfix.mixin;

import com.orrecipebookfix.PickupEcho;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe completed main-thread updates only. Never cancel or change the update. */
@Mixin(ClientPacketListener.class)
public abstract class PickupSyncMixin {
	@Inject(method = "handleContainerSetSlot", at = @At("RETURN"))
	private void orfix$slotApplied(ClientboundContainerSetSlotPacket packet, CallbackInfo ci) {
		if (Minecraft.getInstance().gui.screen() instanceof PickupEcho.View view) {
			view.orfix$afterInventorySync(packet);
		}
	}

	@Inject(method = {"handleContainerContent", "handleSetCursorItem", "handleSetPlayerInventory"}, at = @At("RETURN"))
	private void orfix$inventoryApplied(CallbackInfo ci) {
		if (Minecraft.getInstance().gui.screen() instanceof PickupEcho.View view) {
			view.orfix$afterInventorySync(null);
		}
	}
}
