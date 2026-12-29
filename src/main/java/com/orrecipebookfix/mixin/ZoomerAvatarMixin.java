package com.orrecipebookfix.mixin;

import com.orrecipebookfix.render.BackSwagLayer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
abstract class ZoomerAvatarMixin {
	@SuppressWarnings({"rawtypes", "unchecked"})
	@Inject(method = "<init>", at = @At("TAIL"))
	private void orfix$previewLayer(CallbackInfo ci) {
		((ZoomerLayerAccess) this).orfix$addPreviewLayer(new BackSwagLayer((RenderLayerParent) this));
	}
}
