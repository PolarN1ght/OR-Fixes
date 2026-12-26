package com.orrecipebookfix.mixin;

import com.orrecipebookfix.horse.PegasusTack;
import net.minecraft.client.renderer.entity.DisplayRenderer;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import net.minecraft.world.entity.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(DisplayRenderer.ItemDisplayRenderer.class)
public abstract class PegasusTackMixin {
	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Display$ItemDisplay;"
		+ "Lnet/minecraft/client/renderer/entity/state/ItemDisplayEntityRenderState;F)V", at = @At("TAIL"))
	private void orfix$fitTack(Display.ItemDisplay entity, ItemDisplayEntityRenderState state,
			float partialTick, CallbackInfo ci) {
		PegasusTack.fit(entity, state, partialTick);
	}
}
