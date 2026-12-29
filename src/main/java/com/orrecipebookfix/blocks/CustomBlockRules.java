package com.orrecipebookfix.blocks;

import com.orrecipebookfix.compat.jade.JadeBlockNames;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Model identity is shared by mining and building. Never infer a custom block from a tuned note. */
public final class CustomBlockRules {
	private CustomBlockRules() {}

	public enum Family {
		VANILLA, INTERACTIVE, WOOD, STONE, DECOR;
		public boolean building() {
			return this == WOOD || this == STONE || this == DECOR;
		}
	}

	public static Family family(String model) {
		if (model == null) return Family.VANILLA;
		String path;
		if (model.startsWith("originrealms:block/")) path = model.substring("originrealms:block/".length());
		else if (model.startsWith("minecraft:custom/")) path = model.substring("minecraft:custom/".length());
		else if (model.startsWith("custom/")) path = model.substring("custom/".length());
		else return Family.VANILLA;
		if (path.startsWith("misc_blocks/wood/") || path.startsWith("aether/natural/wood/")) return Family.WOOD;
		if (path.startsWith("minerals/") || path.startsWith("aether/minerals/") || path.contains("holystone")
			|| path.startsWith("misc_blocks/stone/") || path.startsWith("misc_blocks/concrete/")
			|| path.startsWith("misc_blocks/terracotta/")) return Family.STONE;
		if (path.startsWith("misc_blocks/earth/")) {
			if (path.contains("dirt") || path.contains("mud") || path.contains("soil")
					|| path.contains("sand") && !path.contains("sandstone") || path.contains("ash/")) return Family.DECOR;
			return Family.STONE;
		}
		if (path.startsWith("misc_blocks/quilted_wool/") || path.startsWith("misc_blocks/moss/")
			|| path.startsWith("misc_blocks/ice/") || path.startsWith("misc_blocks/mushroom/")) return Family.DECOR;
		// Workstations, barrels, planters and unclassified new models belong to the server.
		return Family.INTERACTIVE;
	}

	public static Family family(BlockState state) {
		if (!state.is(Blocks.NOTE_BLOCK)) return Family.VANILLA;
		String model = JadeBlockNames.noteModel(state);
		if (model == null && MiningMaterials.noteOre(state) != null) return Family.STONE;
		return family(model);
	}

	// Do not use the interactive planter as a surface, even if a pack
	// assigns it a generic building texture.
	public static boolean buildingSurface(BlockState state) {
		return family(state).building() && !(state.is(Blocks.NOTE_BLOCK)
			&& state.getValue(net.minecraft.world.level.block.NoteBlock.INSTRUMENT).name().equals("BANJO")
			&& state.getValue(net.minecraft.world.level.block.NoteBlock.NOTE) == 12
			&& !state.getValue(net.minecraft.world.level.block.NoteBlock.POWERED));
	}
}
