package de.handymod.client;

import com.mojang.blaze3d.platform.InputConstants;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class HandyModClient implements ClientModInitializer {
	public static final String MOD_ID = "handymod";

	private static KeyMapping openPhoneKey;

	@Override
	public void onInitializeClient() {
		// Taste zum Oeffnen des Handys (Standard: P), in den Steuerungs-Einstellungen aenderbar.
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(MOD_ID, "main"));
		openPhoneKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.handymod.open_phone", InputConstants.Type.KEYBOARD, InputConstants.KEY_P, category));

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (openPhoneKey.consumeClick()) {
				// Wie beim Inventar: nur oeffnen, wenn im Spiel und kein anderes Menue offen ist.
				if (client.player != null && client.gui.screen() == null) {
					client.gui.setScreen(new PhoneScreen());
				}
			}

			// Die Kamera braucht ein paar Ticks Wartezeit, bis das Menue weg ist.
			PhoneCamera.tick(client);
		});
	}
}
