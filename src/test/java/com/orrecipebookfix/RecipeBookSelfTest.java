package com.orrecipebookfix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/** Pure-logic checks for the recipe-book ingredient matcher (no Minecraft runtime). */
public final class RecipeBookSelfTest {
	private static int checks;
	private static int failures;

	public static void main(String[] args) {
		coreCases();
		randomAgainstBruteForce();
		end();
	}

	private static void coreCases() {
		Map<String, Integer> mud = new HashMap<>();
		mud.put("polymer:originrealms:mud", 55);
		expect("custom item satisfies its own identity",
			IngredientMatcher.canMatch(List.of(List.of("polymer:originrealms:mud")), mud));
		expect("plain paper does not satisfy a custom paper-based item",
			!IngredientMatcher.canMatch(
				List.of(List.of("polymer:originrealms:mud_bricks"), List.of("polymer:originrealms:mud_bricks")), mud));
		expect("availability counts are honoured",
			IngredientMatcher.canMatch(List.of(List.of("polymer:originrealms:mud"),
				List.of("polymer:originrealms:mud")), mud));
		Map<String, Integer> paperAndMud = new HashMap<>(mud);
		paperAndMud.put("item:minecraft:paper", 1);
		expect("plain item alternative still works",
			IngredientMatcher.canMatch(List.of(List.of("item:minecraft:paper"),
				List.of("polymer:originrealms:mud")), paperAndMud));
		expect("missing plain item does not work",
			!IngredientMatcher.canMatch(List.of(List.of("item:minecraft:paper")), mud));

		Map<String, Integer> twoPlanks = new HashMap<>();
		twoPlanks.put("item:minecraft:oak_planks", 1);
		twoPlanks.put("item:minecraft:spruce_planks", 1);
		expect("duplicate requirement exceeds a single stack count",
			!IngredientMatcher.canMatch(
				List.of(List.of("item:minecraft:oak_planks", "item:minecraft:spruce_planks"),
					List.of("item:minecraft:oak_planks", "item:minecraft:spruce_planks"),
					List.of("item:minecraft:oak_planks", "item:minecraft:spruce_planks")),
				twoPlanks));
		expect("exactly enough alternatives",
			IngredientMatcher.canMatch(
				List.of(List.of("item:minecraft:oak_planks", "item:minecraft:spruce_planks"),
					List.of("item:minecraft:oak_planks", "item:minecraft:spruce_planks")),
				twoPlanks));

		Map<String, Integer> tight = new HashMap<>();
		tight.put("A", 1);
		tight.put("B", 1);
		expect("reassignment works",
			IngredientMatcher.canMatch(List.of(List.of("A", "B"), List.of("B")), tight));
		expect("no assignment when only one type is available",
			!IngredientMatcher.canMatch(List.of(List.of("A", "B"), List.of("B")), Map.of("B", 1)));
	}

	private static void randomAgainstBruteForce() {
		Random random = new Random(20261220L);
		String[] types = {"A", "B", "C", "D", "E"};
		for (int round = 0; round < 6000; round++) {
			int cellCount = 1 + random.nextInt(5);
			int typeCount = 1 + random.nextInt(types.length);
			Map<String, Integer> available = new HashMap<>();
			for (int i = 0; i < typeCount; i++) {
				available.put(types[i], random.nextInt(4));
			}
			List<List<String>> cells = new ArrayList<>();
			for (int c = 0; c < cellCount; c++) {
				List<String> options = new ArrayList<>();
				for (int i = 0; i < typeCount; i++) {
					if (random.nextBoolean()) {
						options.add(types[i]);
					}
				}
				if (options.isEmpty()) {
					options.add(types[random.nextInt(typeCount)]);
				}
				cells.add(options);
			}
			boolean expected = brute(cells, available, 0);
			boolean actual = IngredientMatcher.canMatch(cells, available);
			if (expected != actual) {
				failures++;
				checks++;
				System.out.println("FAIL: random round " + round + " cells=" + cells + " available=" + available
					+ " expected=" + expected + " actual=" + actual);
				return;
			}
			checks++;
		}
	}

	private static boolean brute(List<List<String>> cells, Map<String, Integer> available, int index) {
		if (index >= cells.size()) {
			return true;
		}
		for (String option : cells.get(index)) {
			int have = available.getOrDefault(option, 0);
			if (have <= 0) {
				continue;
			}
			available.put(option, have - 1);
			boolean ok = brute(cells, available, index + 1);
			available.put(option, have);
			if (ok) {
				return true;
			}
		}
		return false;
	}

	private static void expect(String name, boolean condition) {
		checks++;
		if (!condition) {
			failures++;
			System.out.println("FAIL: " + name);
		}
	}

	private static void end() {
		if (failures > 0) {
			System.out.println("FAILED: " + failures + " of " + checks + " recipe-book check(s)");
			System.exit(1);
		}
		System.out.println("all " + checks + " recipe-book checks passed");
	}
}
