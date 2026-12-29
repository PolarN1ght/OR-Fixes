package com.orrecipebookfix;

import net.fabricmc.loader.api.FabricLoader;

public final class Version {
	private Version() {}
	public static String namespace() {
		String game = FabricLoader.getInstance().getModContainer("minecraft").orElseThrow()
			.getMetadata().getVersion().getFriendlyString();
		return "com.orrecipebookfix" + (game.equals("26.1.2") ? ".mc261" : game.startsWith("26.2") ? ".mc262" : "");
	}

	public static boolean is264() {
		return FabricLoader.getInstance().getModContainer("minecraft").orElseThrow()
			.getMetadata().getVersion().getFriendlyString().startsWith("26.4");
	}
}
