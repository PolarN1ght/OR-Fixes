package com.orrecipebookfix.mixin;

import com.orrecipebookfix.OrRecipeBookFix;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * OR+ 8.9.3+ already carries the same recipe-book fix. If the full OR+ mod is installed, leave
 * OR+ in charge and skip this standalone mod's mixins so the two redirects never compete.
 */
public final class RecipeBookFixMixinPlugin implements IMixinConfigPlugin {
	private boolean active;
	private boolean iris;
	private boolean legacy;

	@Override
	public void onLoad(String mixinPackage) {
		var loader = FabricLoader.getInstance();
		String selected = com.orrecipebookfix.Version.namespace();
		legacy = !selected.equals("com.orrecipebookfix");
		if (!mixinPackage.equals(selected + ".mixin")) return;
		active = !loader.isModLoaded("orqol");
		iris = FabricLoader.getInstance().isModLoaded("iris");
		if (!active) {
			OrRecipeBookFix.LOGGER.info("[OR-Fixes] 检测到 OR+，合集自动停用，全部修复交由 OR+ 处理");
		}
	}

	@Override
	public String getRefMapperConfig() {
		return null;
	}

	@Override
	public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
		// The two read-only item accessors are shared with the shader-independent tack fix.
		if (!active) return false;
		if (mixinClassName.endsWith("263Mixin")) return !com.orrecipebookfix.Version.is264();
		if (mixinClassName.endsWith("264Mixin")) return com.orrecipebookfix.Version.is264();
		if (mixinClassName.contains(".mixin.Zoomer")) return FabricLoader.getInstance().isModLoaded("itemzoomer");
		if (mixinClassName.endsWith(".finish.DownloadSkinMixin")
				|| mixinClassName.endsWith(".finish.AtlasReloadMixin")) return iris && com.orrecipebookfix.Version.is264();
		return (iris || !mixinClassName.contains(".mixin.finish.")
			|| mixinClassName.endsWith(".FinishStateAccessor")
			|| mixinClassName.endsWith(".FinishLayerAccessor"));
	}

	@Override
	public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
	}

	@Override
	public List<String> getMixins() {
		if (!active) return List.of();
		// TagSlotDisplay stores a TagKey directly through 26.2. Only newer clients
		// resolve a holder set during packet decoding. Ingredient repair applies to all.
		var names = new java.util.ArrayList<>(List.of(
			"InventoryDragMixin", "Click263Mixin", "PickupSyncMixin",
			"HorseModelMixin", "PegasusTackMixin", "RecipeCollectionMixin", "StackedItemContentsMixin",
			"finish.FinishStateAccessor", "finish.FinishLayerAccessor", "finish.FinishFrameMixin",
			"finish.FinishSubmitMixin", "finish.FinishReloadMixin", "finish.StatueStateMixin",
			"finish.ItemDisplayMixin", "SkinViewMixin", "SkinCacheMixin", "RecipeBookEntryMixin",
			"RecipeRequirementCodecMixin", "RecipeTagListenerMixin", "ZoomerPreviewMixin",
			"ZoomerBrowserHoverMixin", "ZoomerAvatarMixin", "ZoomerLayerAccess", "ZoomerReloadMixin"));
		if (legacy) {
			if (iris) names.addAll(List.of("SpinAccessor", "finish.LegacyFinishIncludeMixin", "finish.LegacyBslEntityMixin"));
		} else {
			names.add("RecipeSlotTagMixin");
			if (iris) names.addAll(List.of("finish.FinishAtlasPaddingMixin", "finish.IrisBslEntityMixin"));
			if (com.orrecipebookfix.Version.is264()) {
				names.addAll(List.of("Click264Mixin", "Draw264Mixin", "finish.DownloadSkinMixin",
					"finish.AtlasReloadMixin"));
			}
		}
		var loader = FabricLoader.getInstance();
		if (loader.isModLoaded("jade")) names.addAll(List.of("JadeEntityVisibilityMixin", "DisplayContextAccessor", "IconCatalogMixin"));
		if (loader.isModLoaded("roughlyenoughitems")) names.addAll(List.of(
			"ReiItemIdentityMixin", "ReiClientMixin", "ReiResourcesMixin", "ReiKeyMixin", "ReiMouseMixin", "ReiScreenMixin"));
		if (loader.isModLoaded("jade") || loader.isModLoaded("litematica") || loader.isModLoaded("buildprint"))
			names.add("MaterialReloadMixin");
		// Projection support uses the tested host API families only.
		if (loader.getModContainer("buildprint").map(mod -> mod.getMetadata().getVersion().getFriendlyString())
				.filter(v -> v.startsWith("0.5.0+26.")).isPresent()) {
			names.addAll(List.of("projection.BpCarriedStores", "projection.BpCarried", "projection.BpCarriedJob"));
			names.addAll(List.of("projection.BpBoxDrop", "projection.BpBoxSpot", "projection.BpRef"));
			names.addAll(List.of("projection.BpTarget", "projection.BpList", "projection.BpLayers"));
			names.addAll(List.of("projection.BpDiff", "projection.BpTallies", "projection.BpGhost"));
			names.addAll(List.of("projection.BpCompare", "projection.BpWalk", "projection.BpRecords"));
			names.addAll(List.of("projection.BpCompletion", "projection.BpAim", "projection.BpAdjust"));
			names.addAll(List.of("projection.BpLook", "projection.BpTurn", "projection.BpRows"));
			names.addAll(List.of("projection.BpInventory", "projection.BpPlace", "projection.BpAssist"));
		}
		if (loader.getModContainer("litematica").map(mod -> mod.getMetadata().getVersion().getFriendlyString())
				.filter(v -> v.matches("0\\.(27|28|29|30)\\.[0-9]+")).isPresent()) {
			names.addAll(List.of("projection.LtBlockInfo", "projection.LtCache", "projection.LtCounts"));
			names.addAll(List.of("projection.LtEntry", "projection.LtPick", "projection.LtPlace"));
			names.addAll(List.of("projection.LtTurn", "projection.LtWorld"));
		}
		// Dynamic mixins can bypass shouldApplyMixin in Mixin's late discovery pass.
		names.removeIf(name -> !shouldApplyMixin("", "com.orrecipebookfix.mixin." + name));
		return names;
	}

	@Override
	public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName,
			IMixinInfo mixinInfo) {
	}

	@Override
	public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName,
			IMixinInfo mixinInfo) {
	}
}
