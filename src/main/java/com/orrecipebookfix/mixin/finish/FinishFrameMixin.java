package com.orrecipebookfix.mixin.finish;

import com.orrecipebookfix.finish.FinishResources;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class FinishFrameMixin {
	@Inject(method = "render", at = @At("HEAD"))
	private void orfix$beginFrame(CallbackInfo ci) {
		FinishResources.beginFrame();
	}
}
