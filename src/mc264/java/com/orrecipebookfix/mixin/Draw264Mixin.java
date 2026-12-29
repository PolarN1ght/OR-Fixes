package com.orrecipebookfix.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.orrecipebookfix.PickupHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(SlotWidget.class)
abstract class Draw264Mixin {
	@ModifyExpressionValue(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/world/inventory/Slot;getItem()Lnet/minecraft/world/item/ItemStack;"))
	private ItemStack orfix$drawSlot(ItemStack original) {
		return Minecraft.getInstance().gui.screen() instanceof PickupHooks hooks
			&& hooks.orfix$hideDuplicate(((SlotWidget) (Object) this).slot()) ? ItemStack.EMPTY : original;
	}
}
