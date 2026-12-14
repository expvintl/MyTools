package dev.mytools.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.mytools.MyTools;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Singleton holder for all persisted MyTools settings. The JSON file lives at
 * {@code config/mytools.json} inside the game directory.
 */
public final class ModConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mytools.json");

	private static ModConfig instance = new ModConfig();

	public int configVersion = 1;
	public ThemeMode theme = ThemeMode.LIGHT;
	public AutoToolsSettings autoTools = new AutoToolsSettings();
	public AutoFishSettings autoFish = new AutoFishSettings();
	public FallPredictionSettings fallPrediction = new FallPredictionSettings();

	public static ModConfig get() {
		return instance;
	}

	public static void load() {
		if (!Files.exists(FILE)) {
			return;
		}

		try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
			ModConfig loaded = GSON.fromJson(reader, ModConfig.class);
			if (loaded == null) {
				return;
			}
			if (loaded.theme == null) loaded.theme = ThemeMode.LIGHT;
			if (loaded.autoTools == null) loaded.autoTools = new AutoToolsSettings();
			loaded.autoTools.sanitize();
			if (loaded.autoFish == null) loaded.autoFish = new AutoFishSettings();
			loaded.autoFish.sanitize();
			if (loaded.fallPrediction == null) loaded.fallPrediction = new FallPredictionSettings();
			loaded.fallPrediction.sanitize();
			instance = loaded;
		} catch (Exception e) {
			MyTools.LOGGER.error("Failed to read {}", FILE, e);
		}
	}

	public static void save() {
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
				GSON.toJson(instance, writer);
			}
		} catch (IOException e) {
			MyTools.LOGGER.error("Failed to write {}", FILE, e);
		}
	}
}
