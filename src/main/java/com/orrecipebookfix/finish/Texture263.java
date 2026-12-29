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
import net.minecraft.client.renderer.RenderPipelines;

final class Texture263 implements TextureBridge {
	private static final RenderPipeline LIBRARY_PIPELINE = createBakePipeline(true);
	private static final RenderPipeline LEGACY_PIPELINE = createBakePipeline(false);

	private static RenderPipeline createBakePipeline(boolean library) {
		var builder = RenderPipeline.builder(RenderPipelines.POST_PROCESSING_SNIPPET)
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
		return RenderSystem.getCompiledPipeline(library ? LIBRARY_PIPELINE : LEGACY_PIPELINE);
	}

	public RenderPass begin(CommandEncoder encoder, GpuTextureView target) {
		return encoder.createRenderPass(() -> "OR Fixes finish render", target, Optional.empty());
	}

	public GpuTextureView registerAtlas(Identifier id, int width, int height) {
		var atlas = new FinishAtlasTexture(width, height);
		Minecraft.getInstance().getTextureManager().register(id, atlas);
		return atlas.getTextureView();
	}

	public GpuTextureView source(Identifier id) {
		var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
		return texture == null ? null : texture.getTextureView();
	}

	public TextureAtlasSprite sprite(Identifier id) {
		var texture = Minecraft.getInstance().getTextureManager().getTexture(TextureAtlas.LOCATION_BLOCKS);
		return texture instanceof TextureAtlas atlas ? atlas.getSprite(id) : null;
	}

	public NativeImage skin(Identifier id) {
		var texture = Minecraft.getInstance().getTextureManager().getTexture(id);
		return texture instanceof DynamicTexture dynamic ? dynamic.getPixels() : null;
	}

	public void registerSkin(Identifier id, NativeImage out) {
		Minecraft.getInstance().getTextureManager().register(id, new DynamicTexture(id::toString, out));
	}

	private static final class FinishAtlasTexture extends AbstractTexture {
		private FinishAtlasTexture(int width, int height) {
			this.texture = RenderSystem.getDevice().createTexture("OR Fixes finish atlas", 15, GpuFormat.RGBA8_UNORM,
				width, height, 1, 1);
			this.textureView = RenderSystem.getDevice().createTextureView(this.texture);
			// 放大用 NEAREST：烘焙时贴图会被放大若干倍写进图集，LINEAR 放大再把像素细节抹平，
			// 表现就是「开光影后箱子/家具比原版糊」。缩小仍用 LINEAR + mipmap，远处不会闪。
			this.sampler = RenderSystem.getSamplerCache().getSampler(
				AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, FilterMode.LINEAR,
				FilterMode.NEAREST, true);
			RenderSystem.getDevice().createCommandEncoder().clearColorTexture(this.texture, new Vector4f());
		}
	}
}
