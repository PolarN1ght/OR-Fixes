package com.orrecipebookfix.crafting;

import java.util.List;
import java.util.Map;
import net.minecraft.SharedConstants;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.server.Bootstrap;
import net.minecraft.server.RegistryLayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.tags.TagLoader;

/** Load the shipped catalog with the vanilla component codecs, without REI or a server. */
public final class CatalogSelfTest {
	private static void require(boolean ok, String message) {
		if (!ok) throw new AssertionError(message);
	}

	public static void main(String[] args) throws Exception {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		var vanilla = ServerPacksSource.createVanillaPackSource();
		try (var resources = new MultiPackResourceManager(PackType.SERVER_DATA, List.of(vanilla.fullResources()))) {
			var reg = RegistryLayer.createRegistryAccess();
			var access = reg.getAccessForLoading(RegistryLayer.WORLD);
			var tags = TagLoader.loadTagsForExistingRegistries(resources, access);
			var lookups = TagLoader.buildUpdatedLookups(access, tags);
			var full = RegistryDataLoader.load(resources, lookups, RegistryDataLoader.WORLD_REGISTRIES, Runnable::run).join();
			var all = reg.replaceFrom(RegistryLayer.WORLD, full).compositeAccess();
			tags.forEach(x -> x.apply());
			for (var pending : BuiltInRegistries.DATA_COMPONENT_INITIALIZERS.build(all)) pending.apply();
		}
		var items = BrowserItems.initial();
		var groups = BrowserGroups.load();
		var keys = groups.orderedKeys(items.keySet());
		require(keys.size() == 3295 && items.size() == 3295, "Incomplete catalog");
		require(keys.stream().map(BrowserGroups::itemId).distinct().count() == 3173, "Missing variants");
		require(keys.stream().map(groups::group).distinct().count() == 54, "Missing groups");
		require(keys.stream().noneMatch(BrowserItems::isFinishToken), "Unexpected finish");
		require(keys.stream().filter(k -> BrowserGroups.itemId(k).equals("originrealms:wrapped_gift")).count() == 10, "Gifts");
		require(BrowserItems.merge(items, Map.of(), Map.of()).size() == items.size(), "Merge discarded items");
		for (String id : List.of("originrealms:oak_beam", "originrealms:framed_map")) {
			var icon = items.get(id);
			var title = icon.get(DataComponents.ITEM_NAME);
			String expected = id.endsWith("beam") ? "橡木梁" : "装框地图";
			require(BrowserCatalog.forTooltip(id, icon, true).get(DataComponents.ITEM_NAME).getString().equals(expected), id);
			require(icon.get(DataComponents.ITEM_NAME) == title, "Localized the source icon");
		}
		String id = "originrealms:enchanted_book_level_6";
		var book = BrowserCatalog.forTooltip(id, items.get(id), false);
		require(book.get(DataComponents.LORE).lines().getFirst().getString().equals("Maximum level: V"), "Book level");
		System.out.println("Catalog checks passed for " + keys.size() + " entries");
	}
}
