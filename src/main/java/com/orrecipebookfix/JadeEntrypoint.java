package com.orrecipebookfix;

import net.fabricmc.loader.api.FabricLoader;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;

/** Jade calls this only if installed. Leave the full OR+ plugin in charge when present. */
public final class JadeEntrypoint implements IWailaPlugin {
	@Override public void registerClient(IWailaClientRegistration registration) {
		if (FabricLoader.getInstance().isModLoaded("orqol")) return;
		try {
			String plugin = Version.namespace() + ".compat.jade.JadePlugin";
			((IWailaPlugin) Class.forName(plugin).getConstructor().newInstance()).registerClient(registration);
		} catch (ReflectiveOperationException | LinkageError e) {
			OrRecipeBookFix.LOGGER.warn("[OR-Fixes] Jade API unavailable", e);
		}
	}
}
