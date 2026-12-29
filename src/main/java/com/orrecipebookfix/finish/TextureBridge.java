package com.orrecipebookfix.finish;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.CompiledRenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.orrecipebookfix.Version;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.Identifier;

public interface TextureBridge {
	TextureBridge INSTANCE = load();

	private static TextureBridge load() {
		if (!Version.is264()) return new Texture263();
		try {
			// Keep the 26.4-only classes out of verification on older clients.
			return (TextureBridge) Class.forName("com.orrecipebookfix.finish.Texture264").getConstructor().newInstance();
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Missing Minecraft 26.4 adapter", e);
		}
	}

	GpuTextureView registerAtlas(Identifier id, int width, int height);
	GpuTextureView source(Identifier atlas);
	TextureAtlasSprite sprite(Identifier id);
	CompiledRenderPipeline compile(boolean library);
	RenderPass begin(CommandEncoder encoder, GpuTextureView target);
	NativeImage skin(Identifier id);
	void registerSkin(Identifier id, NativeImage out);
}
