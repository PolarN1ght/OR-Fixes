package com.orrecipebookfix.mixin.projection;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.orrecipebookfix.compat.projection.BuildPrintHints;
import com.google.gson.annotations.SerializedName;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.client.player.LocalPlayer;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.orrecipebookfix.compat.jade.ProjectionMaterials;
import com.orrecipebookfix.compat.projection.ProjectionPlacement;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="com.buildprint.schematic.model.BlockStateRef",remap=false)
abstract class BpRef implements ProjectionMaterials.Ref {
	@Shadow public abstract String id();
	@Shadow public abstract Map<String,String> properties();
}

@Pseudo @Mixin(targets="com.buildprint.client.assist.PlaceTargeter$Target",remap=false)
abstract class BpTarget implements ProjectionPlacement.Target {
	@Shadow public abstract BlockPos pos();
	@Shadow public abstract BlockState desired();
}

// Never rewrite BlockStateRef itself: the renderer and schematic writer still need the full state.
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.MaterialList",remap=false)
abstract class BpList {
	@Redirect(method="lambda$fromSchematic$0",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private static String orfix$list(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.LayerCounts",remap=false)
abstract class BpLayers {
	@Redirect(method="lambda$count$0",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private static String orfix$layer(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.SchematicDiff",remap=false)
abstract class BpDiff {
	@Redirect(method={"addRequired","setStatus","lambda$recomputeAggregates$0"},at=@At(value="INVOKE",
		target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"),require=4)
	private String orfix$delta(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.SchematicDiff$LayerTallies",remap=false)
abstract class BpTallies {
	@Redirect(method="change",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private String orfix$tally(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}
@Pseudo @Mixin(targets="com.buildprint.client.render.SchematicGhostCells",remap=false)
abstract class BpGhost {
	@Redirect(method="absent",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private String orfix$focus(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.DiffScanner",remap=false)
abstract class BpCompare {
	@Redirect(method="classify",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private static String orfix$compare(@Coerce Object ref) { return ProjectionMaterials.material(ref); }

	@Inject(method="onlyDerivedDiffer",at=@At("HEAD"),cancellable=true)
	private static void orfix$exact(@Coerce Object wanted,@Coerce Object actual,net.minecraft.world.level.block.Block block,
			CallbackInfoReturnable<Boolean> cir) {
		if (!ProjectionMaterials.material(wanted).equals(((ProjectionMaterials.Ref)wanted).id())) cir.setReturnValue(false);
	}
	@WrapOperation(method="classify",at=@At(value="INVOKE",target="Lcom/buildprint/client/render/ModelSymmetry;visuallyEqual(Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/state/BlockState;)Z"))
	private static boolean orfix$axis(BlockState a,BlockState b,Operation<Boolean> original) {
		return ProjectionMaterials.mapped(b) ? a==b : original.call(a,b);
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.assist.NextBlockPlanner$Walk",remap=false)
abstract class BpWalk {
	@Shadow private boolean lastPass;
	@Shadow private boolean anyBlock;
	@Unique private BuildPrintHints orfix$items;
	@Unique private BuildPrintHints orfix$items(Minecraft mc) {
		if (orfix$items==null) orfix$items=new BuildPrintHints(mc);
		return orfix$items;
	}
	@Inject(method="carries",at=@At("HEAD"),cancellable=true)
	private void orfix$carries(@Coerce Object ref,CallbackInfoReturnable<Boolean> cir) {
		String id=ProjectionMaterials.material(ref);
		if (!id.equals(((ProjectionMaterials.Ref)ref).id()))
			cir.setReturnValue(anyBlock || orfix$items(Minecraft.getInstance()).carries(id,lastPass));
	}
	@WrapOperation(method="check",at=@At(value="INVOKE",target="Lcom/buildprint/client/assist/PlaceTargeter$Target;desired()Lnet/minecraft/world/level/block/state/BlockState;"))
	private BlockState orfix$target(@Coerce Object value,Operation<BlockState> original,@Share("walk") LocalRef<ProjectionPlacement.Target> found) {
		found.set((ProjectionPlacement.Target)value);
		return original.call(value);
	}
	@Inject(method="check",at=@At(value="INVOKE",target="Lcom/buildprint/client/assist/BoneMealSupport;placementItems(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/List;"),cancellable=true)
	private void orfix$hint(Minecraft mc,@Coerce Object cell,CallbackInfoReturnable<Object> cir,@Share("walk") LocalRef<ProjectionPlacement.Target> found) {
		var t=found.get();
		if (t==null || !ProjectionMaterials.mapped(t.desired())) return;
		var check=orfix$items(mc).check(mc,t,lastPass,anyBlock);
		if (check!=null) cir.setReturnValue(check);
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.BuildRecords",remap=false)
abstract class BpRecords {
	@Inject(method="placed",at=@At("HEAD"),cancellable=true)
	private static void orfix$once(@Coerce Object loaded,BlockPos pos,BlockState state,CallbackInfo ci) {
		if (ProjectionMaterials.mapped(state) && ProjectionPlacement.duplicateRecord(loaded,pos,state)) ci.cancel();
	}
	@ModifyArg(method="placed",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/BuildRecord;placed(Lcom/buildprint/schematic/BuildRecord$Source;Ljava/lang/String;J)V"),index=1)
	private static String orfix$record(String id,@Local(argsOnly=true) BlockState state) {
		return ProjectionMaterials.mapped(state) ? ProjectionMaterials.id(state) : id;
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.BuildCompletion",remap=false)
abstract class BpCompletion {
	@Inject(method="blockName",at=@At("HEAD"),cancellable=true)
	private static void orfix$name(String id,CallbackInfoReturnable<net.minecraft.network.chat.Component> cir) {
		String name=ProjectionMaterials.name(id);
		if (name!=null && ProjectionMaterials.available()) cir.setReturnValue(net.minecraft.network.chat.Component.literal(name));
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.assist.PlaceTargeter",remap=false)
abstract class BpAim {
	@Redirect(method="locate",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private static String orfix$shown(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
}

@Pseudo @Mixin(targets="com.buildprint.client.assist.BlockAdjuster",remap=false)
abstract class BpAdjust {
	@Inject(method="canAdjust",at=@At("HEAD"),cancellable=true)
	private static void orfix$skipNoteTuning(BlockState actual,BlockState desired,CallbackInfoReturnable<Boolean> cir) {
		if (ProjectionMaterials.mapped(desired) || ProjectionMaterials.mapped(actual)) cir.setReturnValue(false);
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.render.LookAtInfoHud",remap=false)
abstract class BpLook {
	@Redirect(method="raycast",at=@At(value="INVOKE",target="Lcom/buildprint/schematic/model/BlockStateRef;id()Ljava/lang/String;"))
	private static String orfix$aim(@Coerce Object ref) { return ProjectionMaterials.material(ref); }
	// World and ghost HUD lines converge here, after BuildPrint resolves the original icon.
	private static final String LINE = "blockLine(Lcom/buildprint/schematic/model/BlockStateRef;Ljava/lang/String;ILnet/minecraft/world/item/ItemStack;)Lcom/buildprint/client/render/LookAtInfoHud$Line;";
	@ModifyVariable(method=LINE,at=@At("HEAD"),argsOnly=true,ordinal=0)
	private static ItemStack orfix$icon(ItemStack original,@Coerce Object ref) {
		var stack=ProjectionMaterials.icon(ProjectionMaterials.material(ref));
		return stack.isEmpty() ? original : stack;
	}
	@ModifyVariable(method=LINE,at=@At(value="STORE"),ordinal=1)
	private static String orfix$name(String original,@Coerce Object ref) {
		String name=ProjectionMaterials.name(ProjectionMaterials.material(ref));
		return name==null ? original : name;
	}
}
@Pseudo @Mixin(targets="com.buildprint.schematic.compare.PlacementTransform",remap=false)
abstract class BpTurn {
	@ModifyReturnValue(method="turn",at=@At("RETURN"))
	private static BlockState orfix$turn(BlockState value,BlockState original,Rotation rotation,Mirror mirror) {
		return ProjectionMaterials.available() ? ProjectionMaterials.rotate(ProjectionMaterials.mirror(value,mirror),rotation) : value;
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.RowItems",remap=false)
abstract class BpRows {
	@Inject(method="stack",at=@At("HEAD"),cancellable=true)
	private static void orfix$icon(String id,CallbackInfoReturnable<ItemStack> cir) {
		if (!ProjectionMaterials.available()) return;
		var stack=ProjectionMaterials.icon(id);
		if (!stack.isEmpty()) cir.setReturnValue(stack);
	}
	@Inject(method="name(Ljava/lang/String;)Ljava/lang/String;",at=@At("HEAD"),cancellable=true)
	private static void orfix$name(String id,CallbackInfoReturnable<String> cir) {
		if (!ProjectionMaterials.available()) return;
		String name=ProjectionMaterials.name(id);
		if (name!=null) cir.setReturnValue(name);
	}
	@Inject(method="name(Ljava/lang/String;Lnet/minecraft/world/item/ItemStack;)Ljava/lang/String;",at=@At("HEAD"),cancellable=true)
	private static void orfix$label(String id,ItemStack stack,CallbackInfoReturnable<String> cir) { orfix$name(id,cir); }
}

@Pseudo @Mixin(targets="com.buildprint.client.gui.InventoryTally",remap=false)
abstract class BpInventory {
	@Shadow @Final private Map<String,Integer> looseDesigns;
	@Shadow @Final private Map<String,Integer> packedDesigns;
	@WrapOperation(method="ofPlayer",at=@At(value="INVOKE",target="Lcom/buildprint/client/gui/InventoryTally;add(Ljava/util/Map;Ljava/util/Map;Lnet/minecraft/world/item/Item;Lnet/minecraft/world/level/block/entity/BannerPatternLayers;I)V"),require=2)
	private static void orfix$separate(Map<Item,Integer> vanilla,Map<String,Integer> designs,Item item,BannerPatternLayers patterns,
			int count,Operation<Void> original,@Local(ordinal=0) ItemStack stack) {
		String id=ProjectionMaterials.stockId(stack);
		if (id==null) original.call(vanilla,designs,item,patterns,count);
		else if (!id.isEmpty()) designs.merge(id,count,Integer::sum);
	}
	@Inject(method="totalForBlock",at=@At("HEAD"),cancellable=true)
	private void orfix$total(String id,CallbackInfoReturnable<Integer> cir) {
		if (ProjectionMaterials.available() && ProjectionMaterials.name(id)!=null) cir.setReturnValue(looseDesigns.getOrDefault(id,0)+packedDesigns.getOrDefault(id,0));
	}
	@Inject(method="packedForBlock",at=@At("HEAD"),cancellable=true)
	private void orfix$packed(String id,CallbackInfoReturnable<Integer> cir) {
		if (ProjectionMaterials.available() && ProjectionMaterials.name(id)!=null) cir.setReturnValue(packedDesigns.getOrDefault(id,0));
	}
}

@Pseudo @Mixin(targets="com.buildprint.client.assist.PlaceExecutor",remap=false)
abstract class BpPlace {
	@Shadow @Final private static boolean[] slotUsed;
	@Shadow @Final private static int[] slotUsedTick;
	@Shadow @Final private static long[] slotClick;
	@Unique private static final String[] orfix$managed = new String[9];

	// Reuse the host's protected-slot and acknowledgement logic without ever marking all paper as owned.
	@ModifyReturnValue(method="ours",at=@At("RETURN"))
	private static boolean orfix$ours(boolean original,int slot,ItemStack stack) {
		if (original || slot<0 || slot>=9 || orfix$managed[slot]==null) return original;
		if (ProjectionMaterials.available() && orfix$managed[slot].equals(ProjectionMaterials.stockId(stack))) return true;
		orfix$managed[slot]=null;
		return false;
	}
	@Inject(method="onLeave",at=@At("HEAD"))
	private static void orfix$leave(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		java.util.Arrays.fill(orfix$managed,null);
		ProjectionPlacement.reset();
	}
	@Inject(method="place(Lnet/minecraft/client/Minecraft;Lcom/buildprint/client/assist/PlaceTargeter$Target;Z)Lcom/buildprint/client/assist/PlaceExecutor$Result;",
		at=@At(value="INVOKE",target="Lcom/buildprint/client/assist/PlaceExecutor;buildsAs(Lnet/minecraft/client/player/LocalPlayer;Lcom/buildprint/client/assist/PlaceTargeter$Target;)Lnet/minecraft/world/level/block/state/BlockState;"),cancellable=true)
	private static void orfix$place(Minecraft mc,@Coerce Object value,boolean faceOnly,CallbackInfoReturnable<Object> cir) {
		var target=(ProjectionPlacement.Target)value;
		if (ProjectionMaterials.available() && ProjectionMaterials.previewOnly(target.desired())) {
			cir.setReturnValue(ProjectionPlacement.waitForMaterial());
			return;
		}
		if (ProjectionMaterials.mapped(target.desired())) cir.setReturnValue(
			ProjectionPlacement.buildPrint(mc,target,orfix$managed,slotUsed,slotUsedTick,slotClick));
	}
}
@Pseudo @Mixin(targets="com.buildprint.client.assist.BuildAssist",remap=false)
abstract class BpAssist {
	@Inject(method="adjustInPlace",at=@At("HEAD"),cancellable=true)
	private static void orfix$neverTune(Minecraft mc,@Coerce Object value,CallbackInfoReturnable<Object> cir) {
		var target=(ProjectionPlacement.Target)value;
		if (ProjectionMaterials.mapped(target.desired()) || ProjectionMaterials.mapped(mc.level.getBlockState(target.pos())))
			cir.setReturnValue(null);
	}
	@WrapOperation(method="pickBlock",at=@At(value="INVOKE",target="Lcom/buildprint/client/assist/BoneMealSupport;placementItems(Lnet/minecraft/world/level/block/state/BlockState;)Ljava/util/List;"))
	private static List<Item> orfix$pick(BlockState state,Operation<List<Item>> original,@Share("custom") LocalBooleanRef handled) {
		if (!ProjectionMaterials.mapped(state)) return original.call(state);
		handled.set(true);
		ProjectionPlacement.act(Minecraft.getInstance(),null,state,true,false);
		return List.of();
	}
	@ModifyReturnValue(method="pickBlock",at=@At("RETURN"))
	private static boolean orfix$picked(boolean result,@Share("custom") LocalBooleanRef handled) { return result||handled.get(); }
}
