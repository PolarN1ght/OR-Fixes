package com.orrecipebookfix;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** All feature hooks are selected by the mixin plugin. */
public final class OrRecipeBookFixClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		if (FabricLoader.getInstance().isModLoaded("orqol")) return;
		String version = FabricLoader.getInstance().getModContainer(OrRecipeBookFix.MOD_ID)
			.map(container -> container.getMetadata().getVersion().getFriendlyString())
			.orElse("?");
		OrRecipeBookFix.LOGGER.info("[OR-Fixes] 客户端初始化完成（v{}）", version);
	}
}
