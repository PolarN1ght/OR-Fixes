package com.orrecipebookfix;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.resolver.ServerAddress;

/** Only the new interaction and equipment hooks need a server check. */
public final class OriginServer {
	private record Target(String address, boolean origin) {}
	private static volatile Target last;

	private OriginServer() {}

	public static boolean connected() {
		var client = Minecraft.getInstance();
		var server = client == null ? null : client.getCurrentServer();
		if (server == null || server.ip == null) return false;
		var target = last;
		if (target == null || !server.ip.equals(target.address())) {
			last = target = new Target(server.ip, matches(server.ip));
		}
		return target.origin();
	}

	public static boolean matches(String address) {
		if (address == null || address.isBlank()) return false;
		var parsed = ServerAddress.parseString(address);
		if (parsed.getPort() != 25565) return false;
		String host = parsed.getHost();
		if (host.endsWith(".")) host = host.substring(0, host.length() - 1);
		return "play.originrealms.com".equalsIgnoreCase(host)
			|| "spectrum.originrealms.com".equalsIgnoreCase(host);
	}
}
