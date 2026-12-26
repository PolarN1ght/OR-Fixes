package com.orrecipebookfix.smoke.mixin;

import com.orrecipebookfix.smoke.FinishProbe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Test-only observer. Count calls before OE checks its connection and shader state. */
@Mixin(targets = "com.originrealms.enhanced.core.util.finish.FinishRenderHelper", remap = false)
public abstract class OeProbeMixin {
	@Inject(method = "submitWithCompatibility", at = @At("HEAD"))
	private static void orfix$observeOe(CallbackInfoReturnable<Boolean> cir) {
		FinishProbe.oeCalls++;
	}
}
