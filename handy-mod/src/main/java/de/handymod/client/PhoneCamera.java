package de.handymod.client;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;

/**
 * Die Handy-Kamera: schliesst das Menue, wartet kurz und speichert dann ein Bild
 * des Spielfensters in den Ordner "screenshots" (Dateiname beginnt mit "handy_").
 *
 * Die Screenshot-API von Minecraft hat sich zwischen 26.1, 26.2 und 26.3 mehrfach
 * verschoben. Deshalb wird sie hier per Reflection gesucht. Falls sie nicht gefunden
 * wird, erscheint eine Meldung im Chat, das Spiel stuerzt nicht ab.
 */
public final class PhoneCamera {
	private static final int WAIT_TICKS = 4;
	private static final DateTimeFormatter FILE_TIME = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH.mm.ss");

	private static int countdown = 0;

	private PhoneCamera() {
	}

	/** Fordert ein Foto an. Es wird nach ein paar Ticks aufgenommen. */
	public static void request() {
		countdown = WAIT_TICKS;
	}

	public static void tick(Minecraft mc) {
		if (countdown <= 0) {
			return;
		}
		// Solange noch ein Menue offen ist, nicht fotografieren.
		if (mc.gui.screen() != null) {
			return;
		}
		countdown--;
		if (countdown == 0) {
			capture(mc);
		}
	}

	private static void capture(Minecraft mc) {
		try {
			RenderTarget target = findMainRenderTarget(mc);
			Method take = findTakeScreenshot();
			if (target == null || take == null) {
				message(mc, Component.translatable("message.handymod.camera.unsupported").getString());
				return;
			}

			Consumer<NativeImage> consumer = image -> save(mc, image);
			take.invoke(null, target, consumer);
		} catch (ReflectiveOperationException | RuntimeException e) {
			message(mc, Component.translatable("message.handymod.camera.failed", String.valueOf(e.getMessage())).getString());
		}
	}

	private static void save(Minecraft mc, NativeImage image) {
		// Das Schreiben der PNG-Datei laeuft im Hintergrund, damit das Spiel nicht ruckelt.
		Thread thread = new Thread(() -> {
			try (image) {
				Path dir = FabricLoader.getInstance().getGameDir().resolve("screenshots");
				Files.createDirectories(dir);
				Path file = dir.resolve("handy_" + LocalDateTime.now().format(FILE_TIME) + ".png");
				image.writeToFile(file);
				mc.execute(() -> message(mc, Component.translatable("message.handymod.camera.saved", file.getFileName().toString()).getString()));
			} catch (Exception e) {
				mc.execute(() -> message(mc, Component.translatable("message.handymod.camera.failed", String.valueOf(e.getMessage())).getString()));
			}
		}, "handymod-photo-writer");
		thread.setDaemon(true);
		thread.start();
	}

	private static void message(Minecraft mc, String text) {
		if (mc.player != null) {
			mc.player.sendSystemMessage(Component.literal(text));
		}
	}

	/** Sucht Screenshot.takeScreenshot(RenderTarget, Consumer<NativeImage>) (statisch). */
	private static Method findTakeScreenshot() {
		for (Method m : Screenshot.class.getDeclaredMethods()) {
			if (!Modifier.isStatic(m.getModifiers()) || !m.getName().equals("takeScreenshot")) {
				continue;
			}
			Class<?>[] params = m.getParameterTypes();
			if (params.length == 2 && params[0] == RenderTarget.class && params[1] == Consumer.class) {
				m.setAccessible(true);
				return m;
			}
		}
		return null;
	}

	/**
	 * Der Haupt-RenderTarget liegt je nach Version in Minecraft (bis 26.1.2)
	 * oder im GameRenderer (ab 26.2). Gesucht wird eine Methode ohne Parameter,
	 * die einen RenderTarget zurueckgibt.
	 */
	private static RenderTarget findMainRenderTarget(Minecraft mc) throws ReflectiveOperationException {
		RenderTarget fromMinecraft = invokeNoArgRenderTarget(Minecraft.class, mc);
		if (fromMinecraft != null) {
			return fromMinecraft;
		}

		for (var field : Minecraft.class.getDeclaredFields()) {
			if (field.getType() == GameRenderer.class) {
				field.setAccessible(true);
				Object renderer = field.get(mc);
				if (renderer != null) {
					RenderTarget target = invokeNoArgRenderTarget(GameRenderer.class, renderer);
					if (target != null) {
						return target;
					}
				}
			}
		}
		return null;
	}

	private static RenderTarget invokeNoArgRenderTarget(Class<?> owner, Object instance) throws ReflectiveOperationException {
		for (Method m : owner.getMethods()) {
			if (m.getParameterCount() == 0 && m.getReturnType() == RenderTarget.class && !Modifier.isStatic(m.getModifiers())) {
				return (RenderTarget) m.invoke(instance);
			}
		}
		return null;
	}
}
