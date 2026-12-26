package com.orrecipebookfix.horse;

import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.CustomModelDataProperty;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Map;

/** Keep only exact horse models from vanilla's already decoded item tree. */
public final class HorseModels {
	private static final Identifier STAR = Identifier.withDefaultNamespace("firework_star");
	private static final String PREFIX = "custom/generated/pet_horse/";
	private static volatile Int2ObjectOpenHashMap<String> parts = new Int2ObjectOpenHashMap<>();

	private HorseModels() {}

	public static void reload(Map<Identifier, ClientItem> items) {
		var next = new Int2ObjectOpenHashMap<String>();
		var star = items.get(STAR);
		if (star != null) collect(star.model(), next, new IntOpenHashSet());
		parts = next;
		PegasusTack.clear();
	}

	private static void collect(ItemModel.Unbaked model, Int2ObjectOpenHashMap<String> out, IntOpenHashSet seen) {
		if (model instanceof CompositeModel.Unbaked composite) {
			for (var child : composite.models()) collect(child, out, seen);
		} else if (model instanceof RangeSelectItemModel.Unbaked range
				&& range.property() instanceof CustomModelDataProperty data
				&& data.index() == 0 && range.scale() == 1.0f) {
			for (var entry : range.entries()) {
				int id = (int) entry.threshold();
				if (id != entry.threshold()) continue;
				// No guessing between competing models, or across gaps in the dispatch table.
				if (!seen.add(id)) {
					out.remove(id);
				} else if (entry.model() instanceof CuboidItemModelWrapper.Unbaked block) {
					var path = block.model();
					if (path.getNamespace().equals("minecraft") && path.getPath().startsWith(PREFIX)) {
						out.put(id, path.getPath().substring(PREFIX.length()));
					}
				}
			}
		}
	}

	static String part(ItemStack stack) {
		var table = parts;
		if (table.isEmpty() || !stack.is(Items.FIREWORK_STAR)) return null;
		var data = stack.get(DataComponents.CUSTOM_MODEL_DATA);
		Float cmd = data == null ? null : data.getFloat(0);
		if (cmd == null || cmd != cmd.intValue() || !STAR.equals(stack.get(DataComponents.ITEM_MODEL))) return null;
		return table.get(cmd.intValue());
	}
}
