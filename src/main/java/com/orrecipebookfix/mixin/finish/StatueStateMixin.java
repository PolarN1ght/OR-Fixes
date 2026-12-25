package com.orrecipebookfix.mixin.finish;

import com.orrecipebookfix.statue.StatueRenderer;
import com.orrecipebookfix.statue.StatueState;
import net.minecraft.client.renderer.entity.state.ItemDisplayEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemDisplayEntityRenderState.class)
public abstract class StatueStateMixin implements StatueState {
	@Unique private StatueRenderer.Part orfix$part;

	@Override public StatueRenderer.Part orfix$statue() { return orfix$part; }
	@Override public void orfix$statue(StatueRenderer.Part part) { orfix$part = part; }
}
