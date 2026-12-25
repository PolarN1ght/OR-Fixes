package com.orrecipebookfix.smoke;

import java.lang.reflect.Field;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.level.GameType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Test-only driver: join the isolated quick-play world, open the inventory, show the recipe book,
 * take a screenshot, then stop. It does not go onto the share jar.
 */
public final class SmokeDriver implements ClientModInitializer {
	private static final Logger LOG = LoggerFactory.getLogger("orfix-smoke");

	@Override
	public void onInitializeClient() {
		Thread thread = new Thread(SmokeDriver::run, "orfix-smoke-driver");
		thread.setDaemon(true);
		thread.start();
	}

	private static void run() {
		Minecraft minecraft = Minecraft.getInstance();
		try {
			long deadline = System.nanoTime() + 180_000_000_000L;
			while (System.nanoTime() < deadline) {
				if (minecraft.player != null && minecraft.level != null && minecraft.gui.screen() == null) {
					break;
				}
				Thread.sleep(200L);
			}
			if (minecraft.player == null || minecraft.level == null) {
				LOG.error("[orfix-smoke] world did not become ready");
				minecraft.execute(minecraft::stop);
				return;
			}
			LOG.info("[orfix-smoke] world ready, screen={}", minecraft.gui.screen());
			var server = minecraft.getSingleplayerServer();
			if (server != null) {
				server.executeIfPossible(() -> {
					if (!server.getPlayerList().getPlayers().isEmpty()) {
						server.getPlayerList().getPlayers().getFirst().setGameMode(GameType.SURVIVAL);
					}
				});
				Thread.sleep(1500L);
				LOG.info("[orfix-smoke] switched local player to survival, screen={}", minecraft.gui.screen());
			}
			minecraft.execute(() -> minecraft.gui.setScreen(null));
			Thread.sleep(500L);
			Thread.sleep(1500L);
			minecraft.execute(() -> minecraft.gui.setScreen(new InventoryScreen(minecraft.player)));
			Thread.sleep(1500L);
			minecraft.execute(() -> {
				if (minecraft.gui.screen() instanceof AbstractRecipeBookScreen<?> screen) {
					try {
						Field field = AbstractRecipeBookScreen.class.getDeclaredField("recipeBookComponent");
						field.setAccessible(true);
						RecipeBookComponent<?> book = (RecipeBookComponent<?>) field.get(screen);
						LOG.info("[orfix-smoke] recipe book visible before={}", book.isVisible());
						if (!book.isVisible()) {
							book.toggleVisibility();
						}
						LOG.info("[orfix-smoke] recipe book visible after={}", book.isVisible());
					} catch (Throwable error) {
						LOG.error("[orfix-smoke] could not toggle the recipe book", error);
					}
				} else {
					LOG.warn("[orfix-smoke] inventory screen did not open: {}", minecraft.gui.screen());
				}
			});
			Thread.sleep(5000L);
			minecraft.execute(() -> Screenshot.grab(minecraft.gameDirectory, "orfix-smoke.png",
				minecraft.gameRenderer.mainRenderTarget(), 1,
				message -> LOG.info("[orfix-smoke] screenshot: {}", message.getString())));
			Thread.sleep(3000L);
			LOG.info("[orfix-smoke] done, screen={}", minecraft.gui.screen());
			minecraft.execute(minecraft::stop);
		} catch (Throwable error) {
			LOG.error("[orfix-smoke] driver failed", error);
			try {
				minecraft.execute(minecraft::stop);
			} catch (Throwable ignored) {
			}
		}
	}
}
