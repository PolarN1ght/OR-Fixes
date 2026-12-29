package com.orrecipebookfix.render;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.item.ItemStackRenderState;

// Only synthetic previews carry extra equipment. Live players keep their vanilla state.
final class PreviewAvatar extends AvatarRenderState {
	final ItemStackRenderState back = new ItemStackRenderState();
	BackSwagLayer.Balloon balloon;
}
