package de.zonlykroks.isotopia.config;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.platform.Platform;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;

public final class ConfigFile {
	private static final FieldNamingPolicy NAMING = FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES;
	private static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(NAMING).create();
	private static final Gson PRETTY = new GsonBuilder().setFieldNamingPolicy(NAMING).setPrettyPrinting().create();

	private ConfigFile() {
	}

	public static Path directory() {
		return Platform.get().configDirectory().resolve(Isotopia.MOD_ID);
	}

	static IsotopiaConfig load() {
		Path file = directory().resolve("config.json");
		IsotopiaConfig config = new IsotopiaConfig();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				// lenient so old files with comments still load
				IsotopiaConfig read = GSON.fromJson(JsonParser.parseReader(reader), IsotopiaConfig.class);
				if (read != null) {
					config = read;
				}
			} catch (IOException | JsonParseException | IllegalStateException e) {
				Isotopia.LOGGER.error("Failed to read {}, using defaults (old file saved as config.json.broken)", file, e);
				backUp(file);
			}
		}
		sanitize(config, new IsotopiaConfig(), "");
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, PRETTY.toJson(config) + "\n", StandardCharsets.UTF_8);
		} catch (IOException e) {
			Isotopia.LOGGER.error("Could not write {}", file, e);
		}
		return config;
	}

	private static void backUp(Path file) {
		try {
			Files.copy(file, file.resolveSibling("config.json.broken"), StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			Isotopia.LOGGER.error("Could not back up {}", file, e);
		}
	}

	public static String toJson(IsotopiaConfig config) {
		return GSON.toJson(config);
	}

	public static IsotopiaConfig fromJson(String json) {
		IsotopiaConfig config = GSON.fromJson(json, IsotopiaConfig.class);
		sanitize(config, new IsotopiaConfig(), "");
		return config;
	}

	private static void sanitize(Object config, Object defaults, String path) {
		for (Field field : fields(config.getClass())) {
			String name = path + NAMING.translateName(field);
			try {
				Object value = field.get(config);
				Object fallback = field.get(defaults);
				if (value == null) {
					field.set(config, fallback);
				} else if (isSection(field)) {
					sanitize(value, fallback, name + ".");
				} else if (value instanceof Number number) {
					ConfigEntry entry = field.getAnnotation(ConfigEntry.class);
					double clamped = Math.clamp(number.doubleValue(), entry.min(), entry.max());
					if (clamped != number.doubleValue()) {
						Isotopia.LOGGER.warn("Config value {} = {} out of range [{}, {}], using {}", name, number, entry.min(), entry.max(), clamped);
						field.set(config, convert(clamped, field.getType()));
					}
				}
			} catch (IllegalAccessException e) {
				throw new IllegalStateException(e);
			}
		}
	}

	private static Object convert(double value, Class<?> type) {
		if (type == int.class) {
			return (int) value;
		}
		if (type == long.class) {
			return (long) value;
		}
		if (type == float.class) {
			return (float) value;
		}
		return value;
	}

	private static boolean isSection(Field field) {
		return field.getType().getDeclaringClass() == IsotopiaConfig.class;
	}

	// getDeclaredFields keeps declaration order on HotSpot
	private static List<Field> fields(Class<?> type) {
		return Arrays.stream(type.getDeclaredFields())
			.filter(field -> Modifier.isPublic(field.getModifiers()))
			.filter(field -> !Modifier.isStatic(field.getModifiers()))
			.toList();
	}
}
