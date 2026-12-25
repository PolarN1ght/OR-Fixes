package com.orrecipebookfix.mixin;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.orrecipebookfix.SkinView;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(RenderInfo.class)
public abstract class SkinViewMixin implements SkinView {
	@Shadow private GpuTextureView textureView;

	@Override public boolean orfix$closed() {
		return textureView != null && textureView.isClosed();
	}

	// Existing suppliers can still hold an old RenderInfo after a page change.
	// Let vanilla resolve the current GPU view without changing the player's profile.
	@Inject(method = "textureView", at = @At("HEAD"))
	private void orfix$rebind(CallbackInfoReturnable<GpuTextureView> cir) {
		if (orfix$closed()) textureView = null;
	}
}
