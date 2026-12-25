package com.orrecipebookfix.smoke.mixin;

import com.orrecipebookfix.smoke.FinishProbe;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class FinishProbeMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void orfix$probe(CallbackInfo ci) {
        FinishProbe.tick((Minecraft)(Object)this);
    }
}
