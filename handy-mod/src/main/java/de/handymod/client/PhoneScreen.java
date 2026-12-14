package de.handymod.client;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.regex.Pattern;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

/** Das Handy-Menue: Uhrzeit, Koordinaten, Nachricht senden und Kamera. */
public class PhoneScreen extends Screen {
	/** Minecraft-Spielernamen: 1 bis 16 Zeichen, nur Buchstaben, Ziffern und Unterstrich. */
	private static final Pattern PLAYER_NAME = Pattern.compile("[A-Za-z0-9_]{1,16}");
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

	private EditBox nameBox;
	private EditBox messageBox;
	private String status = "";
	private int statusColor = 0xFFFFFFFF;

	public PhoneScreen() {
		super(Component.translatable("screen.handymod.phone.title"));
	}

	@Override
	protected void init() {
		int cx = this.width / 2;
		int top = Math.max(10, this.height / 2 - 90);

		this.nameBox = new EditBox(this.font, cx - 100, top + 62, 200, 20,
				Component.translatable("screen.handymod.phone.name"));
		this.nameBox.setMaxLength(16);
		this.nameBox.setHint(Component.translatable("screen.handymod.phone.name"));
		this.addRenderableWidget(this.nameBox);

		this.messageBox = new EditBox(this.font, cx - 100, top + 88, 200, 20,
				Component.translatable("screen.handymod.phone.message"));
		this.messageBox.setMaxLength(200);
		this.messageBox.setHint(Component.translatable("screen.handymod.phone.message"));
		this.addRenderableWidget(this.messageBox);

		this.addRenderableWidget(Button.builder(Component.translatable("screen.handymod.phone.send"), button -> sendMessage())
				.bounds(cx - 100, top + 114, 200, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.handymod.phone.camera"), button -> {
			PhoneCamera.request();
			this.onClose();
		}).bounds(cx - 100, top + 140, 200, 20).build());

		this.addRenderableWidget(Button.builder(Component.translatable("screen.handymod.phone.close"), button -> this.onClose())
				.bounds(cx - 100, top + 166, 200, 20).build());

		this.setInitialFocus(this.nameBox);
	}

	private void sendMessage() {
		Minecraft mc = this.minecraft;
		if (mc == null || mc.player == null) {
			return;
		}

		String name = this.nameBox.getValue().trim();
		String message = this.messageBox.getValue().trim();

		if (message.isEmpty() || !PLAYER_NAME.matcher(name).matches()) {
			setStatus(Component.translatable("screen.handymod.phone.status.invalid").getString(), 0xFFFF5555);
			return;
		}

		// Nutzt den normalen /msg-Befehl, funktioniert damit auch auf Servern ohne die Mod.
		mc.player.connection.sendCommand("msg " + name + " " + message);
		this.messageBox.setValue("");
		setStatus(Component.translatable("screen.handymod.phone.status.sent", name).getString(), 0xFF55FF55);
	}

	private void setStatus(String text, int color) {
		this.status = text;
		this.statusColor = color;
	}

	@Override
	public boolean isPauseScreen() {
		// Das Spiel laeuft im Hintergrund weiter, wie bei einem echten Handy.
		return false;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		super.extractRenderState(graphics, mouseX, mouseY, delta);

		int top = Math.max(10, this.height / 2 - 90);

		drawCentered(graphics, this.title.getString(), top, 0xFFFFFFFF);

		String time = Component.translatable("screen.handymod.phone.time", LocalTime.now().format(TIME_FORMAT)).getString();
		drawCentered(graphics, time, top + 16, 0xFFAAAAAA);

		if (this.minecraft != null && this.minecraft.player != null) {
			BlockPos pos = this.minecraft.player.blockPosition();
			String coords = Component.translatable("screen.handymod.phone.coords", pos.getX(), pos.getY(), pos.getZ()).getString();
			drawCentered(graphics, coords, top + 30, 0xFFAAAAAA);
		}

		if (!this.status.isEmpty()) {
			drawCentered(graphics, this.status, top + 50, this.statusColor);
		}
	}

	private void drawCentered(GuiGraphicsExtractor graphics, String text, int y, int color) {
		int x = this.width / 2 - this.font.width(text) / 2;
		graphics.text(this.font, text, x, y, color, true);
	}
}
