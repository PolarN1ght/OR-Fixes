package com.orrecipebookfix.finish;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.LinkedHashMap;
import net.minecraft.resources.Identifier;

// 26.4 releases CPU pixels after texture upload. Keep a bounded render-thread cache for statues.
public final class SkinPixels {
	private static final LinkedHashMap<Identifier, NativeImage> images = new LinkedHashMap<>(128, .75f, true);
	private SkinPixels() {}

	public static void remember(Identifier id, NativeImage image) {
		int width = image.getWidth(), height = image.getHeight();
		if (width != height || width < 64 || width > 128) return;
		var copy = new NativeImage(width, height, false);
		copy.copyFrom(image);
		var old = images.put(id, copy);
		if (old != null) old.close();
		if (images.size() > 128) images.pollFirstEntry().getValue().close();
	}

	static NativeImage get(Identifier id) {
		return images.get(id);
	}
}
