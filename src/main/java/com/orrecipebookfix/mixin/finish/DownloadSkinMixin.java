package com.orrecipebookfix.mixin.finish;

import com.mojang.blaze3d.platform.NativeImage;
import com.orrecipebookfix.finish.SkinPixels;
import net.minecraft.client.renderer.texture.SkinTextureDownloader;
import net.minecraft.core.ClientAsset;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SkinTextureDownloader.class)
abstract class DownloadSkinMixin {
	@Inject(method = "lambda$registerTextureInManager$0", at = @At("HEAD"), require = 0)
	private void orfix$savePixels(NativeImage image, ClientAsset.Texture texture,
			CallbackInfoReturnable<ClientAsset.Texture> cir) {
		SkinPixels.remember(texture.texturePath(), image);
	}
}
