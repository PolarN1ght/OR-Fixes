package com.orrecipebookfix.mixin.finish;

import com.mojang.blaze3d.vertex.PoseStack;
import com.orrecipebookfix.finish.FinishRenderHelper;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Run before other finish handlers. Leave the original call intact on every fallback.
@Mixin(value = ItemStackRenderState.class, priority = 1100)
public abstract class FinishSubmitMixin {
	@Inject(method = "submit", at = @At("HEAD"), cancellable = true)
	private void orfix$submitFinish(PoseStack pose, SubmitNodeCollector collector, int light,
			int overlay, int outline, CallbackInfo ci) {
		if (FinishRenderHelper.submitWithCompatibility((FinishStateAccessor) this,
				pose, collector, light, overlay, outline)) {
			ci.cancel();
		}
	}
}
