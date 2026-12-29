package com.orrecipebookfix.mixin;

import com.orrecipebookfix.render.TokenTryOn;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderManager.class)
abstract class ZoomerReloadMixin {
	@Inject(method = "apply", at = @At("TAIL"))
	private void orfix$previews(CallbackInfo ci) {
		TokenTryOn.reload(Minecraft.getInstance().getResourceManager());
	}
}
