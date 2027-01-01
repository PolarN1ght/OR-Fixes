package com.orrecipebookfix.mixin.finish;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** BSL 8.2.09p2 uses integer literals with a float entity ID. AMD OpenGL rejects the mixed max overload. */
@Pseudo
@Mixin(targets = "net.irisshaders.iris.opengl.GlShaderBindings", remap = false)
public abstract class IrisBslEntityMixin {
	@ModifyArg(method = "<init>", index = 1, require = 0, at = @At(value = "INVOKE",
			target = "Lcom/mojang/renderpearl/backend/opengl/GlStateManager;glShaderSource(ILjava/lang/String;)V"))
	private String orfix$floatBlockId(String source) {
		return com.orrecipebookfix.finish.BslEntity.fix(source);
	}
}
