package com.orrecipebookfix.mixin.finish;

import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.world.item.ItemDisplayContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ItemStackRenderState.class)
public interface FinishStateAccessor {
	@Accessor("layers") ItemStackRenderState.LayerRenderState[] orfix$layers();
	@Accessor("activeLayerCount") int orfix$activeLayerCount();
	@Accessor("displayContext") ItemDisplayContext orfix$displayContext();
}
