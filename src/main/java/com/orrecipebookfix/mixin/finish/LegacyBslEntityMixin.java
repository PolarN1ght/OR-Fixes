package com.orrecipebookfix.mixin.finish;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Pseudo
@Mixin(targets = "net.irisshaders.iris.gl.shader.ShaderWorkarounds", remap = false)
public abstract class LegacyBslEntityMixin {
    @ModifyVariable(method = "safeShaderSource", at = @At("HEAD"), argsOnly = true, require = 0)
    private static CharSequence orfix$source(CharSequence text) {
        return text instanceof String source ? com.orrecipebookfix.finish.BslEntity.fix(source) : text;
    }
}
