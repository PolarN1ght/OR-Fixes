package com.orrecipebookfix;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

/** Server-specific identity shared by REI comparisons and projection stock. */
public final class ItemsCompat {
	private ItemsCompat() {}

	public static boolean active() { return OriginServer.connected(); }

	public static boolean chinese() {
		return Minecraft.getInstance().getLanguageManager().getSelected().startsWith("zh_");
	}

	/** Null delegates to REI, including its own potion, enchantment and map comparisons. */
	public static String searchKey(ItemStack stack) {
		if (stack == null || stack.isEmpty() || (!stack.has(DataComponents.CUSTOM_DATA)
				&& !stack.has(DataComponents.CUSTOM_MODEL_DATA)) || !active()) return null;
		return key(stack);
	}

	/** The book actually supplies the wrap model. Other shared IDs (e.g. an
	 * enchantment level) can intentionally have a generic ingredient in the book. */
	public static String recipeKey(ItemStack stack) {
		String id = searchKey(stack);
		return "originrealms:wrapped_gift".equals(id) ? id + "/" + stack.get(DataComponents.CUSTOM_MODEL_DATA) : id;
	}

	public static String key(ItemStack stack) {
		String id = polymerId(stack);
		if (id != null && id.startsWith("originrealms:") && Identifier.tryParse(id) != null) return id;
		var model = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		return model == null ? null : "cmd:" + BuiltInRegistries.ITEM.getKey(stack.getItem()) + "=" + model;
	}

	public static String polymerId(ItemStack stack) {
		if (stack == null || stack.isEmpty()) return null;
		var custom = stack.get(DataComponents.CUSTOM_DATA);
		if (custom == null) return null;
		return custom.copyTag().getCompound("$polymer:stack").flatMap(tag -> tag.getString("id")).orElse(null);
	}

	public static boolean isPlaceableProxy(ItemStack stack) {
		return (stack.is(net.minecraft.world.item.Items.STICK) || stack.is(net.minecraft.world.item.Items.PAPER)
				|| stack.is(net.minecraft.world.item.Items.FIREWORK_STAR))
			&& !stack.isDamageableItem()
			&& !stack.hasNonDefault(DataComponents.TOOL)
			&& !stack.hasNonDefault(DataComponents.MAX_DAMAGE)
			&& stack.getMaxStackSize() > 1;
	}
}
