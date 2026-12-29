package com.orrecipebookfix.mixin;

import com.google.gson.JsonParser;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.orrecipebookfix.OrRecipeBookFix;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.resources.model.ClientItemInfoLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Do not make the vanilla menu resolve thousands of server-only models. */
@Mixin(ClientItemInfoLoader.class)
abstract class IconCatalogMixin {
	@ModifyReturnValue(method = "lambda$scheduleLoad$0", at = @At("RETURN"))
	private static Map<Identifier, Resource> orfix$icons(Map<Identifier, Resource> items, ResourceManager manager) {
		var key = Identifier.fromNamespaceAndPath(OrRecipeBookFix.MOD_ID, "items/jade_block_icon.json");
		if (!manager.getNamespaces().contains("originrealms") || items.containsKey(key)) return items;
		var catalog = manager.getResource(key.withPath("jade_block_icon.json")).orElse(null);
		if (catalog == null) return items;
		var result = new HashMap<>(items);
		try (var reader = catalog.openAsReader()) {
			var root = JsonParser.parseReader(reader).getAsJsonObject();
			for (var element : root.getAsJsonObject("model").getAsJsonArray("entries")) {
				var model = element.getAsJsonObject().getAsJsonObject("model");
				var id = Identifier.parse(model.get("model").getAsString());
				if (manager.getResource(id.withPath("models/" + id.getPath() + ".json")).isEmpty()) {
					// Keep the threshold. Removing it would show the previous item's icon.
					model.addProperty("model", "minecraft:item/paper");
				}
			}
			var json = root.toString().getBytes(StandardCharsets.UTF_8);
			result.put(key, new Resource(catalog.source(), () -> new ByteArrayInputStream(json)));
		} catch (IOException | RuntimeException e) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes] Cannot resolve Jade icon catalogue", e);
		}
		return result;
	}
}
