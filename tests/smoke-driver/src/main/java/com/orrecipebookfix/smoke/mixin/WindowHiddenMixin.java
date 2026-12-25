package com.orrecipebookfix.smoke.mixin;

import com.mojang.blaze3d.platform.Window;
import com.mojang.renderpearl.api.device.GpuBackend;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Test-only: create the SDL window hidden so this smoke run never puts a window on screen. */
@Mixin(Window.class)
public abstract class WindowHiddenMixin {
	@Redirect(
		method = "createWindow(Lcom/mojang/renderpearl/api/device/GpuBackend;IILjava/lang/String;)J",
		at = @At(
			value = "INVOKE",
			target = "Lcom/mojang/renderpearl/api/device/GpuBackend;createWindow(Ljava/lang/String;IIJ)J"))
	private long orfix$createHiddenWindow(GpuBackend backend, String title, int width, int height, long flags) {
		return backend.createWindow(title, width, height, flags | 8L);
	}
}
