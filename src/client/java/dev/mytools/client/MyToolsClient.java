package dev.mytools.client;

import com.mojang.blaze3d.platform.InputConstants;
import dev.mytools.MyTools;
import dev.mytools.client.feature.AutoFishEngine;
import dev.mytools.client.feature.AutoToolsEngine;
import dev.mytools.client.feature.FallPredictionEngine;
import dev.mytools.client.ui.screen.MyToolsScreen;
import dev.mytools.config.ModConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.event.client.player.ClientPreAttackCallback;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

public final class MyToolsClient implements ClientModInitializer {
	public static final KeyMapping.Category KEY_CATEGORY = KeyMapping.Category.register(MyTools.id("main"));
	public static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		ModConfig.load();

		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.mytools.open_menu",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_RSHIFT,
				KEY_CATEGORY
		));

		ClientTickEvents.START_CLIENT_TICK.register(MyToolsClient::onStartTick);
		ClientPreAttackCallback.EVENT.register((client, player, mousePresses) -> {
			AutoToolsEngine.onPreAttack(client, player);
			return false;
		});
	}

	private static void onStartTick(Minecraft client) {
		while (openMenuKey.consumeClick()) {
			Screen current = client.gui.screen();
			if (current == null) {
				client.gui.setScreen(new MyToolsScreen(null));
			} else if (current instanceof MyToolsScreen menu) {
				menu.onClose();
			}
		}

		AutoToolsEngine.onStartTick(client);
		AutoFishEngine.onStartTick(client);
		FallPredictionEngine.onStartTick(client);
	}
}
