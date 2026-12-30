package com.orrecipebookfix.mixin;

import com.orrecipebookfix.crafting.RecipeLookup;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.renderer.ShaderManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
abstract class ReiClientMixin {
	@Inject(method = "tick", at = @At("TAIL"))
	private void orfix$catalogTick(CallbackInfo ci) {
		RecipeLookup.update((Minecraft)(Object)this);
	}
}

@Mixin(ShaderManager.class)
abstract class ReiResourcesMixin {
	@Inject(method = "apply", at = @At("TAIL"))
	private void orfix$catalogResources(CallbackInfo ci) {
		RecipeLookup.reload(Minecraft.getInstance().getResourceManager());
	}
}

@Mixin(KeyboardHandler.class)
abstract class ReiKeyMixin {
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void orfix$cancel(long window, int action, KeyEvent event, CallbackInfo ci) {
		if (action != 0 && RecipeLookup.key(window, event)) ci.cancel();
	}
}

@Mixin(MouseHandler.class)
abstract class ReiMouseMixin {
	@Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
	private void orfix$click(long window, MouseButtonInfo button, int action, CallbackInfo ci) {
		if (action == 1 && RecipeLookup.mousePress(Minecraft.getInstance())) ci.cancel();
	}
}

@Mixin(Screen.class)
abstract class ReiScreenMixin {
	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"), cancellable = true)
	private void orfix$progress(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
		if ((Object)this instanceof AbstractContainerScreen<?> screen && RecipeLookup.renderProgress(screen, graphics))
			ci.cancel();
	}

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
	private void orfix$notice(CallbackInfo ci, @Local(argsOnly = true) GuiGraphicsExtractor graphics) {
		if ((Object)this instanceof AbstractContainerScreen<?> screen) RecipeLookup.feedback(screen, graphics);
	}
}
