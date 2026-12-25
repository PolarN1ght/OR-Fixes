package com.orrecipebookfix.statue;

import com.orrecipebookfix.OrRecipeBookFix;
import java.io.IOException;
import java.util.regex.Pattern;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;

/** Read the server's 29 ten-step ramps once per resource reload. */
public final class StonePalette {
	public static final int PALETTE_COUNT = 29;
	private static final int[][] RAMPS = new int[PALETTE_COUNT][];
	private static final Pattern BASE = Pattern.compile("RIG_STONE_BASE_([0-9])\\s*=\\s*0x([0-9a-fA-F]{6})[uU]?");
	private static final Pattern CASE = Pattern.compile("case\\s+(\\d{1,2})\\s*:\\s*rigStonePack\\s*\\(([^)]*)\\)");
	private static final Pattern COLOR = Pattern.compile("0x([0-9a-fA-F]{6})[uU]?");

	private StonePalette() {}

	static int[] get(int index) {
		return RAMPS[index];
	}

	public static void reload(ResourceManager resources) {
		java.util.Arrays.fill(RAMPS, null);
		var resource = resources.getResource(Identifier.parse("minecraft:shaders/include/rig.glsl"));
		if (resource.isEmpty()) return;
		try (var stream = resource.get().open()) {
			byte[] source = stream.readNBytes(256 * 1024);
			parse(new String(source, java.nio.charset.StandardCharsets.UTF_8));
		} catch (IOException ex) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes] 无法读取雕像配色，保留原皮肤", ex);
		}
	}

	private static void parse(String shader) {
		var base = BASE.matcher(shader);
		int mask = 0;
		int[] values = new int[10];
		while (base.find()) {
			int i = Integer.parseInt(base.group(1));
			mask |= 1 << i;
			values[i] = Integer.parseInt(base.group(2), 16);
		}
		if (mask == 1023) RAMPS[0] = values;
		var cases = CASE.matcher(shader);
		while (cases.find()) {
			int id = Integer.parseInt(cases.group(1));
			if (id < 1 || id >= PALETTE_COUNT) continue;
			var colors = COLOR.matcher(cases.group(2));
			int[] ramp = new int[10];
			int n = 0;
			while (n < ramp.length && colors.find()) ramp[n++] = Integer.parseInt(colors.group(1), 16);
			if (n == ramp.length) RAMPS[id] = ramp;
		}
	}
}
