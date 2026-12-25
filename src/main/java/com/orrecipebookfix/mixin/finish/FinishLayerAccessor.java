package com.orrecipebookfix.mixin.finish;

import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ItemStackRenderState.LayerRenderState.class)
public interface FinishLayerAccessor {
	@Accessor("itemTransform") net.minecraft.client.resources.model.cuboid.ItemTransform orfix$itemTransform();
	@Accessor("quads") ItemQuads orfix$quads();
	@Accessor("specialRenderer") SpecialModelRenderer<?> orfix$specialRenderer();
	@Accessor("foilType") ItemStackRenderState.FoilType orfix$foilType();
	// The public tintLayers() creates a list even for untinted models.
	@Accessor("tintLayers") IntList orfix$tintLayers();
	@Invoker("applyTransform") void orfix$applyTransform(PoseStack.Pose pose);
}
