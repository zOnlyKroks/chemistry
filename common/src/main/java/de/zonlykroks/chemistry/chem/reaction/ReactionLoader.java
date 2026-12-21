package de.zonlykroks.chemistry.chem.reaction;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.config.ConfigFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

// Loads reactions on every (re)load: built-ins, then datapack files (data/<ns>/chemistry/reactions),
// then config/chemistry/reactions, then drops the ones disabled in the config.
// Same id replaces, {"id": "...", "remove": true} removes.
public final class ReactionLoader extends SimplePreparableReloadListener<List<ReactionLoader.Source>> {
	public static final Identifier ID = Chemistry.id("reactions");

	private static final FileToIdConverter DATAPACK_FILES = FileToIdConverter.json("chemistry/reactions");

	record Source(String name, JsonElement json) {
	}

	@Override
	protected List<Source> prepare(ResourceManager manager, ProfilerFiller profiler) {
		// so /reload picks up config changes too
		ChemistryConfig.loadLocal();
		List<Source> sources = new ArrayList<>();
		DATAPACK_FILES.listMatchingResources(manager).entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.forEach(entry -> read(DATAPACK_FILES.fileToId(entry.getKey()).toString(), entry.getValue()).ifPresent(sources::add));
		sources.addAll(readConfigFolder());
		return sources;
	}

	@Override
	protected void apply(List<Source> sources, ResourceManager manager, ProfilerFiller profiler) {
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

	private static Optional<Source> read(String name, Resource resource) {
		try (Reader reader = resource.openAsReader()) {
			return Optional.of(new Source(name, JsonParser.parseReader(reader)));
		} catch (IOException | RuntimeException e) {
			Chemistry.LOGGER.error("Could not read reactions from {}: {}", name, e.getMessage());
			return Optional.empty();
		}
	}

	private static List<Source> readConfigFolder() {
		Path folder = ConfigFile.directory().resolve("reactions");
		try {
			Files.createDirectories(folder);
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
}
