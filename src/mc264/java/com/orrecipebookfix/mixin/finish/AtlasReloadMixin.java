package com.orrecipebookfix.mixin.finish;

import com.mojang.blaze3d.systems.RenderSystem;
import com.orrecipebookfix.OrRecipeBookFix;
import com.orrecipebookfix.finish.FinishResources;
import com.orrecipebookfix.finish.FinishTextureCache;
import net.minecraft.client.Minecraft;
import java.util.concurrent.CompletableFuture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Minecraft.class, priority = 1200)
abstract class AtlasReloadMixin {
	@Inject(method = "reloadResourcePacks", at = @At("HEAD"), order = 800)
	private void orfix$beforeReload(CallbackInfoReturnable<CompletableFuture<Void>> cir) {
		if (!FinishResources.ready() || !RenderSystem.isOnRenderThread()
				|| !FinishTextureCache.INSTANCE.hasAtlas()) return;
		var device = RenderSystem.getDevice();
		if (!"OpenGL".equalsIgnoreCase(device.getDeviceInfo().backendName())) return;

		// In 26.4 the manager can replace external providers while old atlas commands
		// are still queued. Only synchronize at the start of a client resource reload.
		var encoder = device.createCommandEncoder();
		try (var fence = encoder.createFence()) {
			encoder.submit();
			if (!fence.awaitCompletion(500_000_000L)) {
				OrRecipeBookFix.LOGGER.warn("[OR-Fixes] Atlas still in use, deferring cleanup to shader reload");
				return;
			}
		}
		FinishResources.releaseBeforeReload();
		OrRecipeBookFix.LOGGER.info("[OR-Fixes] Released OpenGL finish atlas before resource reload");
	}
}
