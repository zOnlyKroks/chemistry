package de.zonlykroks.chemistry.chem;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;

import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;

/**
 * Loads the reactions in play on every datapack (re)load. Starting from the built-in reactions it applies, in order:
 * <ol>
 *   <li>the JSON files of datapacks under {@code data/<namespace>/chemistry/reactions/}, sorted by id;</li>
 *   <li>the JSON files in {@code config/chemistry/reactions/}, sorted by path;</li>
 *   <li>{@link ChemistryConfig.Reactions#disabled}.</li>
 * </ol>
 * A file holds one reaction object or an array of them. A reaction with the id of an earlier one replaces it,
 * and {@code {"id": "...", "remove": true}} removes it. An invalid reaction is logged and skipped.
 */
public final class ReactionLoader extends SimpleReloadListener<List<ReactionLoader.Source>> {
	public static final Identifier ID = Chemistry.id("reactions");

	private static final FileToIdConverter DATAPACK_FILES = FileToIdConverter.json("chemistry/reactions");

	record Source(String name, JsonElement json) {
	}

	@Override
	protected List<Source> prepare(PreparableReloadListener.SharedState state) {
		// /reload also picks up config changes; worldgen settings still need a restart.
		ChemistryConfig.loadLocal();
		List<Source> sources = new ArrayList<>();
		DATAPACK_FILES.listMatchingResources(state.resourceManager()).entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.forEach(entry -> read(DATAPACK_FILES.fileToId(entry.getKey()).toString(), entry.getValue()).ifPresent(sources::add));
		sources.addAll(readConfigFolder());
		return sources;
	}

	@Override
	protected void apply(List<Source> sources, PreparableReloadListener.SharedState state) {
		Reactions.set(merge(sources, ChemistryConfig.local().reactions.disabled));
	}

	static List<Reaction> merge(List<Source> sources, List<String> disabled) {
		ChemistryData data = ChemistryData.get();
		Map<String, Reaction> reactions = new LinkedHashMap<>();
		data.builtinReactions().forEach(reaction -> reactions.put(reaction.id(), reaction));
		int added = 0;
		int replaced = 0;
		int removed = 0;
		int failed = 0;
		for (Source source : sources) {
			List<JsonElement> entries = source.json().isJsonArray() ? source.json().getAsJsonArray().asList() : List.of(source.json());
			for (JsonElement entry : entries) {
				try {
					JsonObject json = entry.getAsJsonObject();
					if (json.has("remove") && json.get("remove").getAsBoolean()) {
						if (reactions.remove(json.get("id").getAsString()) != null) {
							removed++;
						}
						continue;
					}
					Reaction reaction = ChemistryData.parseReaction(json);
					data.validate(reaction);
					if (reactions.put(reaction.id(), reaction) == null) {
						added++;
					} else {
						replaced++;
					}
				} catch (RuntimeException e) {
					failed++;
					Chemistry.LOGGER.error("Skipping a reaction in {}: {}", source.name(), e.getMessage());
				}
			}
		}
		for (String id : disabled) {
			if (reactions.remove(id) != null) {
				removed++;
			}
		}
		Chemistry.LOGGER.info("Loaded {} reactions ({} added, {} replaced, {} removed, {} invalid)",
			reactions.size(), added, replaced, removed, failed);
		return List.copyOf(reactions.values());
	}

	private static java.util.Optional<Source> read(String name, Resource resource) {
		try (Reader reader = resource.openAsReader()) {
			return java.util.Optional.of(new Source(name, JsonParser.parseReader(reader)));
		} catch (IOException | RuntimeException e) {
			Chemistry.LOGGER.error("Could not read reactions from {}: {}", name, e.getMessage());
			return java.util.Optional.empty();
		}
	}

	private static List<Source> readConfigFolder() {
		Path folder = ConfigFile.directory().resolve("reactions");
		try {
			Files.createDirectories(folder);
			writeReadme(folder.resolve("README.md"));
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not create {}", folder, e);
			return List.of();
		}
		List<Source> sources = new ArrayList<>();
		try (Stream<Path> files = Files.walk(folder)) {
			for (Path file : files.filter(path -> path.toString().endsWith(".json")).sorted().toList()) {
				String name = "config/chemistry/reactions/" + folder.relativize(file).toString().replace('\\', '/');
				try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
					sources.add(new Source(name, JsonParser.parseReader(reader)));
				} catch (IOException | RuntimeException e) {
					Chemistry.LOGGER.error("Could not read reactions from {}: {}", name, e.getMessage());
				}
			}
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not list {}", folder, e);
		}
		return sources;
	}

	private static void writeReadme(Path readme) throws IOException {
		if (Files.exists(readme)) {
			return;
		}
		try (InputStream stream = ReactionLoader.class.getResourceAsStream("/chemistry_data/reactions_readme.md")) {
			if (stream != null) {
				Files.copy(stream, readme);
			}
		}
	}
}
