package com.orrecipebookfix.mixin;

import com.google.common.cache.LoadingCache;
import com.orrecipebookfix.SkinView;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.PlayerSkinRenderCache;
import net.minecraft.client.renderer.PlayerSkinRenderCache.RenderInfo;
import net.minecraft.world.item.component.ResolvableProfile;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Refresh only the requested head on demand, never scan or invalidate a page of healthy skins. */
@Mixin(PlayerSkinRenderCache.class)
public abstract class SkinCacheMixin {
	@Shadow @Final private LoadingCache<ResolvableProfile, CompletableFuture<Optional<RenderInfo>>> renderInfoCache;
	@Shadow @Final private LoadingCache<ResolvableProfile, RenderInfo> defaultSkinCache;

	@Inject(method = {"lookup", "createLookup"}, at = @At("HEAD"))
	private void orfix$refreshClosed(ResolvableProfile profile, CallbackInfoReturnable<?> cir) {
		var future = renderInfoCache.getIfPresent(profile);
		if (future != null && future.isDone() && !future.isCompletedExceptionally()
				&& orfix$closed(future.getNow(Optional.empty()).orElse(null))) {
			renderInfoCache.asMap().remove(profile, future);
		}
		var fallback = defaultSkinCache.getIfPresent(profile);
		if (orfix$closed(fallback)) defaultSkinCache.asMap().remove(profile, fallback);
	}

	@Unique private static boolean orfix$closed(RenderInfo info) {
		return info != null && ((SkinView)(Object)info).orfix$closed();
	}
}
