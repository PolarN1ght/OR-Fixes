package com.orrecipebookfix;

import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.category.CategoryRegistry;
import me.shedaniel.rei.api.client.registry.display.DisplayRegistry;
import me.shedaniel.rei.api.client.registry.entry.EntryRegistry;
import net.fabricmc.loader.api.FabricLoader;

/** The game-specific adapter must be selected before any Minecraft types in the plugin link. */
public final class ReiEntrypoint implements REIClientPlugin {
	private final REIClientPlugin plugin = load();

	private static REIClientPlugin load() {
		if (FabricLoader.getInstance().isModLoaded("orqol")) return null;
		try {
			return (REIClientPlugin) Class.forName(Version.namespace() + ".rei.OriginReiPlugin")
				.getConstructor().newInstance();
		} catch (ReflectiveOperationException | LinkageError e) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes] REI plugin unavailable", e);
			return null;
		}
	}

	@Override public void registerEntries(EntryRegistry registry) {
		if (plugin != null) plugin.registerEntries(registry);
	}

	@Override public void registerCategories(CategoryRegistry registry) {
		if (plugin != null) plugin.registerCategories(registry);
	}

	@Override public void registerDisplays(DisplayRegistry registry) {
		if (plugin != null) plugin.registerDisplays(registry);
	}
}
