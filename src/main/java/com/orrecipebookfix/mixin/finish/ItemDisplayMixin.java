package com.orrecipebookfix.mixin.finish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.orrecipebookfix.finish.*;
import com.orrecipebookfix.statue.StatueRenderer;
import com.orrecipebookfix.statue.StatueState;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.Display;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisplayRenderer.ItemDisplayRenderer.class)
public abstract class ItemDisplayMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display$ItemDisplay;"
		+ "Lnet/minecraft/client/renderer/entity/state/ItemDisplayEntityRenderState;F)V", at = @At("TAIL"))
	private void orfix$extract(Display.ItemDisplay entity, ItemDisplayEntityRenderState state,
			float tickDelta, CallbackInfo ci) {
		((StatueState) state).orfix$statue(null);
		var display = entity.itemRenderState();
		if (display == null || !FinishResources.ready()) return;
		var stack = display.itemStack();
		if (stack.is(Items.PLAYER_HEAD)) {
			if (ExternalShaderPipeline.isActive()) StatueRenderer.extract(state, stack.get(DataComponents.PROFILE));
			return;
		}
		var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		if (model == null) return;
		int slot = FurnitureGlass.modelSlot(model.getFloat(0));
		if (slot >= 0 && ExternalShaderPipeline.isActive()) FurnitureGlass.apply(state.item, slot);
	}

	@Inject(method = "submitInner(Lnet/minecraft/client/renderer/entity/state/ItemDisplayEntityRenderState;"
		+ "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;IF)V",
		at = @At("HEAD"), cancellable = true)
	private void orfix$submit(ItemDisplayEntityRenderState state, PoseStack pose,
			SubmitNodeCollector collector, int light, float tickDelta, CallbackInfo ci) {
		if (StatueRenderer.submit(state, pose, collector, light)) ci.cancel();
	}
}
