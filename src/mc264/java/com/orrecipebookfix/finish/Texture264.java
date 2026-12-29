package com.orrecipebookfix.finish;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.CommandEncoder;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.*;
import com.orrecipebookfix.OrRecipeBookFix;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.*;
import net.minecraft.resources.Identifier;
import org.joml.Vector4f;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.renderer.pipeline.RenderPipelines;

public final class Texture264 implements TextureBridge {
	private static final RenderPassLayout LAYOUT =
		RenderPassLayout.simple("OR Fixes finish", GpuFormat.RGBA8_UNORM, 1);
	private static final RenderPipeline LIBRARY_PIPELINE = createBakePipeline(true);
	private static final RenderPipeline LEGACY_PIPELINE = createBakePipeline(false);

	private static RenderPipeline createBakePipeline(boolean library) {
		var builder = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET)
			.withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
			.withLocation(Identifier.fromNamespaceAndPath(OrRecipeBookFix.MOD_ID,
				library ? "pipeline/finish_bake" : "pipeline/finish_bake_legacy"))
			.withVertexShader(Identifier.fromNamespaceAndPath(OrRecipeBookFix.MOD_ID, "core/oe_finish_bake"))
			.withFragmentShader(Identifier.fromNamespaceAndPath(OrRecipeBookFix.MOD_ID, "core/oe_finish_bake"))
			.withBindGroupLayout(BindGroupLayout.builder()
				.withUniform("Sampler0", UniformType.COMBINED_IMAGE_SAMPLER)
				.withUniform("OeFinishBakeInfo", UniformType.UNIFORM_BUFFER)
				.build())
			.withColorTargetState(ColorTargetState.DEFAULT);
		if (library) {
			builder.withShaderDefine("ORQOL_FINISH_LIBRARY");
		}
		return builder.build();
	}

	public CompiledRenderPipeline compile(boolean library) {
		return RenderSystem.getCompiledPipeline(library ? LIBRARY_PIPELINE : LEGACY_PIPELINE, LAYOUT.subpass(0));
	}

	public RenderPass begin(CommandEncoder encoder, GpuTextureView target) {
		return encoder.createRenderPass(() -> "OR Fixes finish render", LAYOUT, target, Optional.empty());
	}

	private static void register(Identifier id, TextureResources resources) {
		Minecraft.getInstance().getTextureManager().registerProvider(id, new ExternalTextureProvider(resources));
	}

	public GpuTextureView registerAtlas(Identifier id, int width, int height) {
		var device = RenderSystem.getDevice();
		var texture = device.createTexture("OR Fixes finish atlas", 15, GpuFormat.RGBA8_UNORM, width, height, 1, 1);
		var view = device.createTextureView(texture);
		var sampler = RenderSystem.getSamplerCache().getSampler(AddressMode.CLAMP_TO_EDGE,
			AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR, FilterMode.NEAREST, true);
		device.createCommandEncoder().clearColorTexture(texture, new Vector4f());
		register(id, new TextureResources(texture, view, sampler));
		return view;
	}

	public GpuTextureView source(Identifier id) {
		var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
		return texture == null ? null : texture.textureView();
	}

	public TextureAtlasSprite sprite(Identifier id) {
		return Minecraft.getInstance().getAtlasManager().getAtlasOrThrow(net.minecraft.data.AtlasIds.BLOCKS).getSprite(id);
	}

	public NativeImage skin(Identifier id) {
		return SkinPixels.get(id);
	}

	public void registerSkin(Identifier id, NativeImage out) {
		try (out) {
			register(id, TextureResources.from2dImage(id::toString, out));
		}
	}
}
