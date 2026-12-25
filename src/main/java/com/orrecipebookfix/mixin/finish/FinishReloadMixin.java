package com.orrecipebookfix.mixin.finish;

import com.orrecipebookfix.finish.FinishResources;
import net.minecraft.client.renderer.ShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderManager.class)
public abstract class FinishReloadMixin {
	@Inject(method = "apply", at = @At("TAIL"))
	private void orfix$invalidate(CallbackInfo ci) {
		FinishResources.invalidate();
	}
}
