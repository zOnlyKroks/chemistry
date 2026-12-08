package de.zonlykroks.chemistry.config;

import de.zonlykroks.chemistry.Chemistry;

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
import java.util.List;

import net.fabricmc.loader.api.FabricLoader;

/**
 * Reads and writes {@code config/chemistry/config.json}: JSON with {@code //} comments, which the file explains itself with.
 * Missing values get their defaults, values outside their range are clamped, and the file is rewritten so it always
 * lists every value with its comment.
 */
public final class ConfigFile {
	private static final FieldNamingPolicy NAMING = FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES;
	private static final Gson GSON = new GsonBuilder().setFieldNamingPolicy(NAMING).create();
	private static final String INDENT = "\t";

	private ConfigFile() {
	}

	public static Path directory() {
		return FabricLoader.getInstance().getConfigDir().resolve(Chemistry.MOD_ID);
	}

	static ChemistryConfig load() {
		Path file = directory().resolve("config.json");
		ChemistryConfig config = new ChemistryConfig();
		if (Files.exists(file)) {
			try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
				// JsonParser.parseReader is lenient, so the // comments are allowed.
				ChemistryConfig read = GSON.fromJson(JsonParser.parseReader(reader), ChemistryConfig.class);
				if (read != null) {
					config = read;
				}
			} catch (IOException | JsonParseException | IllegalStateException e) {
				Chemistry.LOGGER.error("Could not read {}, using the defaults. The broken file is kept as config.json.broken", file, e);
				backUp(file);
			}
		}
		sanitize(config, new ChemistryConfig(), "");
		try {
			Files.createDirectories(file.getParent());
			Files.writeString(file, write(config), StandardCharsets.UTF_8);
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not write {}", file, e);
		}
		return config;
	}

	private static void backUp(Path file) {
		try {
			Files.copy(file, file.resolveSibling("config.json.broken"), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not back up {}", file, e);
		}
	}

	public static String toJson(ChemistryConfig config) {
		return GSON.toJson(config);
	}

	public static ChemistryConfig fromJson(String json) {
		ChemistryConfig config = GSON.fromJson(json, ChemistryConfig.class);
		sanitize(config, new ChemistryConfig(), "");
		return config;
	}

	/**
	 * Replaces missing values with the defaults and clamps numbers into their {@link ConfigEntry} range.
	 */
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
						Chemistry.LOGGER.warn("Config value {} = {} is outside {} to {}, using {}", name, number, entry.min(), entry.max(), clamped);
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

	private static String write(ChemistryConfig config) {
		StringBuilder out = new StringBuilder();
		out.append("// Chemistry config. Comments are allowed; missing values get their defaults.\n");
		out.append("// On a server, the server's file applies to every player.\n");
		writeObject(out, config, "");
		out.append('\n');
		return out.toString();
	}

	private static void writeObject(StringBuilder out, Object object, String indent) {
		out.append("{\n");
		List<Field> fields = fields(object.getClass());
		for (int i = 0; i < fields.size(); i++) {
			Field field = fields.get(i);
			String inner = indent + INDENT;
			ConfigEntry entry = field.getAnnotation(ConfigEntry.class);
			if (entry != null) {
				out.append(inner).append("// ").append(entry.value()).append('\n');
				if (entry.min() != Double.NEGATIVE_INFINITY || entry.max() != Double.POSITIVE_INFINITY) {
					out.append(inner).append("// Range: ").append(bound(entry.min())).append(" to ").append(bound(entry.max())).append('\n');
				}
			}
			out.append(inner).append('"').append(NAMING.translateName(field)).append("\": ");
			try {
				Object value = field.get(object);
				if (isSection(field)) {
					writeObject(out, value, inner);
				} else {
					out.append(GSON.toJson(value));
				}
			} catch (IllegalAccessException e) {
				throw new IllegalStateException(e);
			}
			out.append(i + 1 < fields.size() ? ",\n" : "\n");
			if (isSection(field) && i + 1 < fields.size()) {
				out.append('\n');
			}
		}
		out.append(indent).append('}');
	}

	private static String bound(double value) {
		if (Double.isInfinite(value)) {
			return "any";
		}
		return value == Math.rint(value) ? Long.toString((long) value) : Double.toString(value);
	}

	private static boolean isSection(Field field) {
		return field.getType().getDeclaringClass() == ChemistryConfig.class;
	}

	// Declared fields, which HotSpot returns in declaration order, so the file follows the class.
	private static List<Field> fields(Class<?> type) {
		return java.util.Arrays.stream(type.getDeclaredFields())
			.filter(field -> Modifier.isPublic(field.getModifiers()))
			.filter(field -> !Modifier.isStatic(field.getModifiers()))
			.toList();
	}
}
