package com.orrecipebookfix;

import net.fabricmc.loader.api.FabricLoader;

public final class Version {
	private Version() {}
	public static boolean is264() {
		return FabricLoader.getInstance().getModContainer("minecraft").orElseThrow()
			.getMetadata().getVersion().getFriendlyString().startsWith("26.4");
	}
}
