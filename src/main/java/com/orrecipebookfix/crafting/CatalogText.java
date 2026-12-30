package com.orrecipebookfix.crafting;

import com.google.gson.JsonParser;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.component.ItemLore;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.invoke.MethodHandle;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

final class CatalogText {
	// Component.toFlatList was removed in 26.4. Visit the styled text through
	// the method of this client, preserving badge fonts and inherited styles.
	private static final MethodHandle VISIT = visit();
	private static MethodHandle visit() {
		var type = MethodType.methodType(Optional.class, FormattedText.StyledContentConsumer.class, Style.class);
		for (String method : List.of("visit", "visitUnbounded")) {
			try { return MethodHandles.publicLookup().findVirtual(FormattedText.class, method, type); }
			catch (NoSuchMethodException | IllegalAccessException ignored) {}
		}
		throw new IllegalStateException("Cannot read formatted text");
	}

	static List<Component> parts(Component text) {
		var parts = new ArrayList<Component>();
		FormattedText.StyledContentConsumer<Object> collector = (style, value) -> {
			if (!value.isEmpty()) parts.add(Component.literal(value).withStyle(style));
			return Optional.empty();
		};
		try {
			VISIT.invoke(text, collector, Style.EMPTY);
		} catch (Throwable error) {
			throw new IllegalStateException("Cannot split catalog text", error);
		}
		return parts;
	}

	static Component name(Component source) {
		if (source == null) return null;
		var out = Component.empty();
		boolean changed = false;
		for (var part : parts(source)) {
			String raw = part.getString();
			String zh = raw.isBlank() ? null : lookup(raw.strip());
			if (zh == null) out.append(part);
			else {
				out.append(Component.literal(raw.replace(raw.strip(), zh)).withStyle(part.getStyle()));
				changed = true;
			}
		}
		return changed ? out : source;
	}

	private static final Map<String, String> ZH = load();
	private static Map<String, String> load() {
		var result = new HashMap<String, String>();
		try (var stream = CatalogText.class.getResourceAsStream("/assets/or_recipebook_fix/rei_zh.json")) {
			if (stream != null) JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8))
				.getAsJsonObject().entrySet().forEach(e -> result.put(e.getKey(), e.getValue().getAsString()));
		} catch (Exception e) {
			com.orrecipebookfix.OrRecipeBookFix.LOGGER.warn("[OR-Fixes] Missing catalog translations", e);
		}
		return Map.copyOf(result);
	}
	static String lookup(String key) { return ZH.get(key); }

	static ItemLore levels(String id, Component title, ItemLore lore, boolean zh) {
		if (title == null || !id.startsWith("originrealms:enchanted_book_level_")) return lore;
		int cap = maximum(title.getString().strip().replaceFirst(" [IVX]+$", ""));
		if (cap == 0 || lore.lines().stream().map(Component::getString)
				.anyMatch(s -> s.startsWith("Maximum level:") || s.startsWith("最高等级："))) return lore;
		var lines = new ArrayList<>(lore.lines());
		lines.addFirst(Component.literal(zh ? "最高等级：" : "Maximum level: ").withStyle(ChatFormatting.GRAY)
			.append(Component.literal(List.of("", "I", "II", "III", "IV", "V").get(cap))
				.withStyle(ChatFormatting.GOLD)));
		return new ItemLore(lines);
	}

	// OR sends custom enchantments as plain text. Caps follow the server's enchantment
	// guide and the 26.3 enchantment definitions, not the highest item seen in a chest.
	private static int maximum(String name) {
		return switch (name) {
			case "Aqua Affinity", "Auto Smelt", "Binding Curse", "Channeling", "Flame", "Infinity",
				"Mending", "Multishot", "Silk Touch", "Siphon", "Sneak", "Timber", "Vanishing Curse" -> 1;
			case "Fire Aspect", "Frost Walker", "Knockback", "Punch", "Vaulting" -> 2;
			case "Backstab", "Burst", "Depth Strider", "Excavating", "Fortune", "Looting", "Loyalty",
				"Luck of the Sea", "Lucky Orb", "Lunge", "Lure", "Marathon", "Orb Harvester", "Quick Charge",
				"Respiration", "Retreat", "Riptide", "Soul Collector", "Soul Speed", "Sowing", "Sweeping Edge",
				"Swift Sneak", "Thorns", "Unbreaking", "Wind Burst", "Yielding" -> 3;
			case "Blast Protection", "Breach", "Double Hit", "Explosive", "Feather Falling", "Fire Protection",
				"Leech", "Piercing", "Projectile Protection", "Protection" -> 4;
			case "Bane of Arthropods", "Density", "Efficiency", "Impaling", "Petrify", "Power", "Sharpness", "Smite" -> 5;
			default -> 0;
		};
	}
}
