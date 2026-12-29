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

	@Override
	public void onLoad(String mixinPackage) {
		active = !FabricLoader.getInstance().isModLoaded("orqol");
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
		return null;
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
