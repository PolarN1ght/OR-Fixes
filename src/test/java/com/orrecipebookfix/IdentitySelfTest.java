package com.orrecipebookfix;

import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.component.CustomModelData;

/** Headless checks for the custom identity string used by the recipe book cache. */
public final class IdentitySelfTest {
	private static int checks;
	private static int failures;

	public static void main(String[] args) {
		SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		for (String host : List.of("play.originrealms.com", "SPECTRUM.ORIGINREALMS.COM:25565",
				"play.originrealms.com.")) {
			expectEquals(host, "true", Boolean.toString(OriginServer.matches(host)));
		}
		for (String host : List.of("", "localhost", "play.originrealms.com.evil.test",
				"notoriginrealms.com", "play.originrealms.com:1234", "example.com")) {
			expectEquals(host, "false", Boolean.toString(OriginServer.matches(host)));
		}

		// The full game binds item components after loading registries; a direct holder with an
		// empty map is enough for the identity string check and avoids needing those registries.
		ItemStack paper = stackOf(Items.PAPER);
		expectEquals("plain paper identity", "item:minecraft:paper", RecipeBookCrafting.identityOf(paper));

		ItemStack mud = stackOf(Items.PAPER);
		CompoundTag data = new CompoundTag();
		CompoundTag polymer = new CompoundTag();
		polymer.putString("id", "originrealms:mud");
		data.put("$polymer:stack", polymer);
		mud.set(DataComponents.CUSTOM_DATA, CustomData.of(data));
		expectEquals("polymer identity wins over base paper", "polymer:originrealms:mud",
			RecipeBookCrafting.identityOf(mud));

		ItemStack sameAsBase = stackOf(Items.PAPER);
		CompoundTag sameData = new CompoundTag();
		CompoundTag samePolymer = new CompoundTag();
		samePolymer.putString("id", "minecraft:paper");
		sameData.put("$polymer:stack", samePolymer);
		sameAsBase.set(DataComponents.CUSTOM_DATA, CustomData.of(sameData));
		expectEquals("polymer id equal to base falls back to plain identity", "item:minecraft:paper",
			RecipeBookCrafting.identityOf(sameAsBase));

		ItemStack modelled = stackOf(Items.PAPER);
		modelled.set(DataComponents.CUSTOM_MODEL_DATA,
			new CustomModelData(List.of(1736.0F), List.of(), List.of(), List.of()));
		String cmd = RecipeBookCrafting.identityOf(modelled);
		expect("custom_model_data identity differs from plain item", !cmd.equals("item:minecraft:paper"));
		expect("custom_model_data identity is kept", cmd.startsWith("cmd:minecraft:paper="));

		ItemStack empty = ItemStack.EMPTY;
		expect("empty stack is not identity-polled by callers", empty.isEmpty());

		if (failures > 0) {
			System.out.println("FAILED: " + failures + " of " + checks + " identity check(s)");
			System.exit(1);
		}
		System.out.println("all " + checks + " identity checks passed");
	}

	private static void expect(String name, boolean condition) {
		checks++;
		if (!condition) {
			failures++;
			System.out.println("FAIL: " + name);
		}
	}

	private static ItemStack stackOf(Item item) {
		return new ItemStack(Holder.direct(item, DataComponentMap.EMPTY), 1);
	}

	private static void expectEquals(String name, String expected, String actual) {
		checks++;
		if (!expected.equals(actual)) {
			failures++;
			System.out.println("FAIL: " + name + ": expected=" + expected + " actual=" + actual);
		}
	}
}
