package com.orrecipebookfix.mixin;

import com.orrecipebookfix.compat.jade.JadeBlockNames;
import com.orrecipebookfix.compat.jade.JadeEntityNames;
import com.orrecipebookfix.compat.jade.JadeFurnitureNames;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ShaderManager.class)
abstract class MaterialReloadMixin {
	@Inject(method = "apply", at = @At("TAIL"))
	private void orfix$resources(CallbackInfo ci) {
		var manager = Minecraft.getInstance().getResourceManager();
		JadeBlockNames.reload(manager);
		if (net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("jade")) {
			JadeEntityNames.reload(manager);
			JadeFurnitureNames.reload(manager);
		}
	}
}
