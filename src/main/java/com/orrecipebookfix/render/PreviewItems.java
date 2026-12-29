package com.orrecipebookfix.render;

import com.orrecipebookfix.OriginServer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

final class PreviewItems {
	static boolean active() {
		return OriginServer.connected();
	}

	static boolean isFinishToken(String key) {
		return key != null && key.endsWith("_finish_token");
	}

	static String searchKey(ItemStack stack) {
		if (stack == null || stack.isEmpty() || !active()) return null;
		var custom = stack.get(DataComponents.CUSTOM_DATA);
		if (custom == null) return null;
		String id = custom.copyTag().getCompoundOrEmpty("$polymer:stack").getStringOr("id", "");
		return id.startsWith("originrealms:") ? id : null;
	}
}
