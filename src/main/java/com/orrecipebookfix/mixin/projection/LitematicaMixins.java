package com.orrecipebookfix.mixin.projection;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.google.common.collect.ImmutableList;
import com.orrecipebookfix.compat.jade.ProjectionMaterials;
import com.orrecipebookfix.compat.projection.ProjectionPlacement;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;
@Pseudo @Mixin(targets="fi.dy.masa.litematica.render.OverlayRenderer",remap=false)
abstract class LtBlockInfo {
	@Shadow @Final private java.util.List<String> blockInfoLines;
	@Inject(method="addBlockInfoLines",at=@At("HEAD"),cancellable=true)
	private void orfix$blockInfo(BlockState state,CallbackInfo ci) {
		if (ProjectionMaterials.available() && ProjectionMaterials.appendBlockInfo(state,blockInfoLines)) ci.cancel();
	}
}

@Pseudo @Mixin(targets="fi.dy.masa.litematica.materials.MaterialCache",remap=false)
abstract class LtCache {
	@Inject(method={"getRequiredBuildItemForState(Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/item/ItemStack;",
		"getItemForDisplayNameForState"},at=@At("HEAD"),cancellable=true,require=2)
	private void orfix$item(BlockState state,CallbackInfoReturnable<ItemStack> cir) {
		if (!ProjectionMaterials.available()) return;
		var stack=ProjectionMaterials.icon(state);
		if (!stack.isEmpty()) cir.setReturnValue(stack);
	}
	@Inject(method="getRequiredBuildItemForState(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/item/ItemStack;",
		at=@At("HEAD"),cancellable=true)
	private void orfix$located(BlockState state,Level world,BlockPos pos,CallbackInfoReturnable<ItemStack> cir) { orfix$item(state,cir); }
}

// Only normalize keys made by Litematica. Leave MaLiLib's global equality and the user's stacks unchanged.
@Pseudo @Mixin(targets="fi.dy.masa.litematica.materials.MaterialListUtils",remap=false)
abstract class LtCounts {
	@ModifyArgs(method={"convertStatesToStacks","getInventoryItemCounts","getStoredItemCounts","getBundleItemCounts","updateAvailableCounts"},
		at=@At(value="INVOKE",target="Lfi/dy/masa/malilib/util/data/ItemType;<init>(Lnet/minecraft/world/item/ItemStack;ZZ)V"))
	private static void orfix$key(Args args) {
		ItemStack stack=args.get(0);
		if (!ProjectionMaterials.available() || !ProjectionMaterials.compareComponents(stack)) return;
		ItemStack key=ProjectionMaterials.key(stack);
		if (!key.isEmpty()) args.set(0,key);
		args.set(2,true);
	}
}
@Pseudo @Mixin(targets="fi.dy.masa.litematica.materials.MaterialListEntry",remap=false)
abstract class LtEntry {
	@ModifyArgs(method="<init>",at=@At(value="INVOKE",target="Lfi/dy/masa/malilib/util/data/ItemType;<init>(Lnet/minecraft/world/item/ItemStack;ZZ)V"))
	private void orfix$distinct(Args args) {
		if (ProjectionMaterials.available() && ProjectionMaterials.compareComponents(args.get(0))) args.set(2,true);
	}
}

@Pseudo @Mixin(targets="fi.dy.masa.litematica.util.InventoryUtils",remap=false)
abstract class LtPick {
	@Inject(method="schematicWorldPickBlock",at=@At("HEAD"),cancellable=true)
	private static void orfix$pick(ItemStack stack,BlockPos pos,Level schematic,Minecraft mc,CallbackInfo ci) {
		if (!ProjectionMaterials.available() || !ProjectionMaterials.synthetic(stack)) return;
		ci.cancel();
		if (schematic!=null) ProjectionPlacement.act(mc,pos,schematic.getBlockState(pos),false,false);
	}
}

// At this point the host has checked the configured easy-place mode, range, replaceability and its cooldown.
@Pseudo @Mixin(targets={"fi.dy.masa.litematica.util.WorldUtils","fi.dy.masa.litematica.util.EasyPlaceUtils"},remap=false)
abstract class LtPlace {
	@Inject(method={"doEasyPlaceAction","handleEasyPlace()Lnet/minecraft/world/InteractionResult;"},
		at=@At(value="INVOKE",target="Lfi/dy/masa/litematica/util/InventoryUtils;schematicWorldPickBlock(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/Level;Lnet/minecraft/client/Minecraft;)V"),cancellable=true)
	private static void orfix$easy(CallbackInfoReturnable<InteractionResult> cir,@Local(ordinal=0) BlockState desired,@Local(ordinal=0) BlockPos pos) {
		if (!ProjectionMaterials.available()) return;
		if (ProjectionMaterials.previewOnly(desired)) {
			cir.setReturnValue(InteractionResult.FAIL);
			return;
		}
		if (!ProjectionMaterials.mapped(desired)) return;
		var result=ProjectionPlacement.act(Minecraft.getInstance(),pos,desired,false,true);
		cir.setReturnValue(result==ProjectionPlacement.Result.PLACED ? InteractionResult.SUCCESS : InteractionResult.FAIL);
	}
}
@Pseudo @Mixin(targets={"fi.dy.masa.litematica.util.SchematicPlacingUtils","fi.dy.masa.litematica.util.WorldPlacingUtils",
	"fi.dy.masa.litematica.util.SchematicUtils"},remap=false)
abstract class LtTurn {
	@WrapOperation(method={"placeBlocksWithinChunk","placeBlocksToProtoChunk","getUntransformedBlockState"},
		at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;rotate(Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private static BlockState orfix$turn(BlockState state,Rotation turn,Operation<BlockState> original) {
		var result=original.call(state,turn);
		return ProjectionMaterials.available() ? ProjectionMaterials.rotate(result,turn) : result;
	}
	@WrapOperation(method={"placeBlocksWithinChunk","placeBlocksToProtoChunk","getUntransformedBlockState"},
		at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;mirror(Lnet/minecraft/world/level/block/Mirror;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private static BlockState orfix$mirror(BlockState state,Mirror turn,Operation<BlockState> original) {
		var result=original.call(state,turn);
		return ProjectionMaterials.available() ? ProjectionMaterials.mirror(result,turn) : result;
	}
}
@Pseudo @Mixin(targets="fi.dy.masa.litematica.schematic.LitematicaSchematic",remap=false)
abstract class LtWorld {
	@WrapOperation(method="placeBlocksToWorld",
		at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;rotate(Lnet/minecraft/world/level/block/Rotation;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState orfix$turn(BlockState state,Rotation turn,Operation<BlockState> original) {
		var result=original.call(state,turn);
		return ProjectionMaterials.available() ? ProjectionMaterials.rotate(result,turn) : result;
	}
	@WrapOperation(method="placeBlocksToWorld",
		at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/state/BlockState;mirror(Lnet/minecraft/world/level/block/Mirror;)Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState orfix$mirror(BlockState state,Mirror turn,Operation<BlockState> original) {
		var result=original.call(state,turn);
		return ProjectionMaterials.available() ? ProjectionMaterials.mirror(result,turn) : result;
	}
}
