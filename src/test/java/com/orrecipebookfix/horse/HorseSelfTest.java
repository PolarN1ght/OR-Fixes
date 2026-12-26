package com.orrecipebookfix.horse;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.renderer.item.ClientItem;
import net.minecraft.client.renderer.item.CompositeModel;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.RangeSelectItemModel;
import net.minecraft.client.renderer.item.properties.numeric.CustomModelDataProperty;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomModelData;
import org.joml.Vector3f;

public final class HorseSelfTest {
	private static final Identifier STAR = Identifier.withDefaultNamespace("firework_star");
	private static int count;

	private static void check(boolean ok) {
		if (!ok) throw new AssertionError("horse check " + count);
		count++;
	}

	private static RangeSelectItemModel.Entry entry(float threshold, String path) {
		return new RangeSelectItemModel.Entry(threshold, new CuboidItemModelWrapper.Unbaked(
			Identifier.parse(path), Optional.empty(), List.of()));
	}

	private static ItemStack item(float cmd) {
		var stack = new ItemStack(Holder.direct(Items.FIREWORK_STAR, DataComponentMap.EMPTY), 1);
		stack.set(DataComponents.ITEM_MODEL, STAR);
		stack.set(DataComponents.CUSTOM_MODEL_DATA, new CustomModelData(List.of(cmd), List.of(), List.of(), List.of()));
		return stack;
	}

	public static void main(String[] args) {
		net.minecraft.SharedConstants.tryDetectVersion();
		net.minecraft.server.Bootstrap.bootStrap();
		String folder = "custom/generated/pet_horse/";
		var table = new RangeSelectItemModel.Unbaked(Optional.empty(), new CustomModelDataProperty(0), 1,
			List.of(entry(1, folder + "bridle"), entry(3, folder + "frozen_pegasus__body"),
				entry(4, folder + "saddle"), entry(4, "item/paper"), entry(4, folder + "saddle"),
				entry(5, "example:" + folder + "bridle"), entry(6.5f, folder + "bridle")), Optional.empty());
		var star = new ClientItem(new CompositeModel.Unbaked(List.of(table), Optional.empty()),
			ClientItem.Properties.DEFAULT);
		HorseModels.reload(Map.of(STAR, star));
		check("bridle".equals(HorseModels.part(item(1))));
		check("frozen_pegasus__body".equals(HorseModels.part(item(3))));
		for (float id : new float[]{0, 1.1f, 2, 4, 5, 6, 6.5f, 7}) check(HorseModels.part(item(id)) == null);
		var preview = item(1);
		preview.set(DataComponents.ITEM_MODEL, Identifier.parse("generated:pet_preview/pet_horse/frozen_pegasus"));
		check(HorseModels.part(preview) == null);
		HorseModels.reload(Map.of());
		check(HorseModels.part(item(1)) == null);
		var point = new Vector3f(10.2f, 10.5f, .5f).div(16);
		check(PegasusTack.bridle(point).mul(16).distance(11.65f, 11, -6.5f) < .0001f);
		check(point.x() == 10.2f / 16);
		System.out.println("all " + count + " horse checks passed");
	}
}
