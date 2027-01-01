package com.orrecipebookfix.finish;

import net.minecraft.client.Minecraft;
import net.minecraft.client.TextureFilteringMethod;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** One-time adjustment at resource reload. Keep the 16x16 animation phase in atlas coordinates. */
public final class FinishAtlasPadding {
	private FinishAtlasPadding() {}

	public static String align(String source, String declaration, int bits) {
		if (bits <= 1 || !declaration.strip().equals("const vec2 FINISH_ATLAS=vec2(1.);")) return source;
		int start = source.indexOf("else if(finish==5.){");
		if (start < 0) return source;
		int end = source.indexOf("}else if(finish==6.)", start);
		if (end < 0) return source;
		String branch = source.substring(start, end);
		if (!branch.contains("vec2(16.,288.)") || !branch.contains("vec2(64.,288.)")
				|| branch.split("\\+FINISH_ATLAS\\)/dim", -1).length != 7) return source;
		// 26.3 Stitcher: (1 << mipLevel) << clamp(anisotropyBits - 1, 0, 4).
		// The item atlas has mip level zero. Only the six lookups in finish 5 use this correction.
		int padding = 1 << Math.min(bits - 1, 4);
		String fixed = branch.replace("+FINISH_ATLAS)/dim", "+vec2(" + padding + ".))/dim");
		return source.substring(0, start) + fixed + source.substring(end);
	}

	public static String adjust(String source, Identifier id, Resource resource) {
		if (!id.getPath().equals("shaders/include/finishes.glsl") || !id.getNamespace().equals("minecraft")) return source;
		var client = Minecraft.getInstance();
		if (client == null || client.options == null
				|| client.options.textureFiltering().get() != TextureFilteringMethod.ANISOTROPIC) return source;
		int bits = client.options.maxAnisotropyBit().get();
		if (bits <= 1) return source;
		// Leave future packs with a corrected origin or a different layout alone.
		try {
			var atlas = resource.source().getResource(PackType.CLIENT_RESOURCES,
					Identifier.withDefaultNamespace("shaders/include/finish_atlas.glsl"));
			if (atlas == null) return source;
			try (var stream = atlas.get()) {
				String declaration = new String(stream.readNBytes(256), StandardCharsets.UTF_8);
				return FinishAtlasPadding.align(source, declaration, bits);
			}
		} catch (IOException | RuntimeException ignored) {
			return source;
		}
	}
}
