package nl.donuthud.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;

import nl.donuthud.DonutHudMod;

public final class DonutHudClient implements ClientModInitializer {
	private static KeyMapping menuKey;
	private static int openCountdown = -1;

	private static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(DonutHudMod.MOD_ID, path);
	}

	/** Opens the menu two ticks from now (a command is run while the chat screen is still closing). */
	public static void openMenuLater() {
		openCountdown = 2;
	}

	@Override
	public void onInitializeClient() {
		Config.load();
		ChatParser.compile();

		KeyMapping.Category category = KeyMapping.Category.register(id("main"));
		menuKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.donuthud.menu", InputConstants.Type.KEYBOARD, InputConstants.KEY_RSHIFT, category));

		HudElementRegistry.addFirst(id("sky"), Hud::renderSky);
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("main"), Hud::render);

		ClientReceiveMessageEvents.GAME.register(ChatParser::onGameMessage);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (menuKey.consumeClick()) {
				client.gui.setScreen(new MenuScreen());
			}
			if (openCountdown > 0 && --openCountdown == 0) {
				openCountdown = -1;
				client.gui.setScreen(new MenuScreen());
			}
		});

		// Theme colours over every vanilla menu (our own menu draws its own background).
		ScreenEvents.BEFORE_INIT.register((client, screen, w, h) -> {
			if (screen instanceof MenuScreen) {
				return;
			}
			ScreenEvents.afterBackground(screen).register((s, g, mouseX, mouseY, tickProgress) -> {
				if (Config.I.tintMenus) {
					int acc = Theme.accent();
					g.fillGradient(0, 0, s.width, s.height, Colors.alpha(acc, 70), Colors.alpha(acc, 12));
				}
			});
		});

		ClientCommandRegistrationCallback.EVENT.register((dispatcher, buildContext) -> Commands.register(dispatcher));

		TikTokBridge.start();
		Runtime.getRuntime().addShutdownHook(new Thread(Config::save, "DonutHUD-Save"));
		DonutHudMod.LOGGER.info("DonutHUD client ready. Press Right Shift or type /dhud.");
	}
}
