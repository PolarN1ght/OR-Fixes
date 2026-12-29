package com.orrecipebookfix.compat.jade;

import com.google.gson.JsonParser;
import com.orrecipebookfix.OrRecipeBookFix;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** Only the final title is localized. Resolution caches and icon IDs keep their catalogue keys. */
final class JadeTitles {
	private static final Map<String, String> ENGLISH = load();

	private JadeTitles() {}

	static int count() {
		return ENGLISH.size();
	}

	static String display(String key, boolean useChinese) {
		return useChinese ? key : ENGLISH.getOrDefault(key, key);
	}

	private static Map<String, String> load() {
		try (var in = JadeTitles.class.getResourceAsStream("/assets/or_recipebook_fix/jade_titles_en.json")) {
			if (in == null) throw new java.io.IOException("Missing jade_titles_en.json");
			var root = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
			Map<String, String> titles = new HashMap<>();
			root.entrySet().forEach(entry -> titles.put(entry.getKey(), entry.getValue().getAsString()));
			return Map.copyOf(titles);
		} catch (Exception ex) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes][jade] English title catalogue unavailable", ex);
			return Map.of();
		}
	}
}
