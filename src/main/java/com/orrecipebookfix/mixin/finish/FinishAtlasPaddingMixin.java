package com.orrecipebookfix.mixin.finish;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.orrecipebookfix.finish.FinishAtlasPadding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.client.renderer.ShaderManager;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** Both the server item shader and the Iris bake include this library. */
@Mixin(ShaderManager.class)
public abstract class FinishAtlasPaddingMixin {
	@ModifyExpressionValue(method = "loadInclude", require = 0, at = @At(value = "INVOKE",
		target = "Lnet/minecraft/server/packs/resources/Resource;readAllAsString()Ljava/lang/String;"))
	private static String orfix$alignBlueFinish(String source, Identifier id, Resource resource) {
		return FinishAtlasPadding.adjust(source, id, resource);
	}
}
