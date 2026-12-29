package com.orrecipebookfix.finish;

import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

/**
 * Detect the active Origin Realms shader resources, including on proxy connections.
 * Look them up only after reload. No server handshake or address tracking is needed.
 */
public final class FinishResources {
	private static volatile boolean dirty = true;
	private static boolean ready;

	private FinishResources() {}

	public static void invalidate() {
		dirty = true;
	}

	public static boolean ready() {
		return ready && !dirty;
	}

	/** Resume on ShaderManager.apply, once new resources can safely be sampled. */
	public static void releaseBeforeReload() {
		ready = false;
		FinishTextureCache.INSTANCE.clear();
		FurnitureGlass.clear();
		com.orrecipebookfix.statue.StoneTextureCache.clear();
	}

	public static void beginFrame() {
		if (dirty) {
			// Release old GPU resources on the render thread, before any new item submission.
			if (ready) releaseBeforeReload();
			var resources = Minecraft.getInstance().getResourceManager();
			ready = resources.getResource(Identifier.parse("originsenhanced:shaders/include/oe_finish_runtime.glsl")).isPresent()
				&& resources.getResource(Identifier.parse("minecraft:shaders/include/finishes.glsl")).isPresent()
				&& resources.getResource(Identifier.parse("or_recipebook_fix:shaders/core/oe_finish_bake.fsh")).isPresent();
			if (ready) com.orrecipebookfix.statue.StonePalette.reload(resources);
			dirty = false;
		}
		if (ready) {
			com.orrecipebookfix.statue.StoneTextureCache.beginFrame();
			FinishTextureCache.beginFrame();
		}
	}
}
