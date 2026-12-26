package com.orrecipebookfix.mixin;

import com.orrecipebookfix.horse.HorseModels;
import java.util.Map;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientItemInfoLoader.LoadedClientInfos.class)
public abstract class HorseModelMixin {
	@Inject(method = "<init>", at = @At("RETURN"))
	private void orfix$indexHorseModels(Map<Identifier, ClientItem> contents, CallbackInfo ci) {
		HorseModels.reload(contents);
	}
}
