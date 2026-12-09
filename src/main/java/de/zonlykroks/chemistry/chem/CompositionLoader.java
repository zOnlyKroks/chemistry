package de.zonlykroks.chemistry.chem;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.config.ConfigFile;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.Resource;

import net.fabricmc.fabric.api.resource.v1.reloader.SimpleReloadListener;

// Loads extra composition rules on every (re)load: datapack files (data/<ns>/chemistry/compositions), then
// config/chemistry/compositions. They come before the bundled rules, so a pack can give another mod's items a
// formula, or change one of ours. Tooltips are drawn client side, so the client's own packs are what a player sees.
public final class CompositionLoader extends SimpleReloadListener<List<CompositionLoader.Source>> {
	public static final Identifier ID = Chemistry.id("compositions");

	private static final FileToIdConverter DATAPACK_FILES = FileToIdConverter.json("chemistry/compositions");

	public record Source(String name, JsonElement json) {
	}

	@Override
	protected List<Source> prepare(PreparableReloadListener.SharedState state) {
		List<Source> sources = new ArrayList<>();
		DATAPACK_FILES.listMatchingResources(state.resourceManager()).entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.forEach(entry -> read(DATAPACK_FILES.fileToId(entry.getKey()).toString(), entry.getValue()).ifPresent(sources::add));
		sources.addAll(readConfigFolder());
		return sources;
	}

	@Override
	protected void apply(List<Source> sources, PreparableReloadListener.SharedState state) {
		Compositions.setExtraRules(merge(sources));
	}

	// What a client that is not running the server itself can see: its own config folder.
	public static List<Compositions.Rule> configRules() {
		return merge(readConfigFolder());
	}

	static List<Compositions.Rule> merge(List<Source> sources) {
		List<Compositions.Rule> rules = new ArrayList<>();
		for (Source source : sources) {
			try {
				rules.addAll(Compositions.parse(source.json()));
			} catch (RuntimeException e) {
				Chemistry.LOGGER.error("Skipping the composition rules in {}: {}", source.name(), e.getMessage());
			}
		}
		if (!rules.isEmpty()) {
			Chemistry.LOGGER.info("Loaded {} extra composition rules", rules.size());
		}
		return rules;
	}

	private static Optional<Source> read(String name, Resource resource) {
		try (Reader reader = resource.openAsReader()) {
			return Optional.of(new Source(name, JsonParser.parseReader(reader)));
		} catch (IOException | RuntimeException e) {
			Chemistry.LOGGER.error("Could not read composition rules from {}: {}", name, e.getMessage());
			return Optional.empty();
		}
	}

	private static List<Source> readConfigFolder() {
		Path folder = ConfigFile.directory().resolve("compositions");
		try {
			Files.createDirectories(folder);
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not create {}", folder, e);
			return List.of();
		}
		List<Source> sources = new ArrayList<>();
		try (Stream<Path> files = Files.walk(folder)) {
			for (Path file : files.filter(path -> path.toString().endsWith(".json")).sorted().toList()) {
				String name = "config/chemistry/compositions/" + folder.relativize(file).toString().replace('\\', '/');
				try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
					sources.add(new Source(name, JsonParser.parseReader(reader)));
				} catch (IOException | RuntimeException e) {
					Chemistry.LOGGER.error("Could not read composition rules from {}: {}", name, e.getMessage());
				}
			}
		} catch (IOException e) {
			Chemistry.LOGGER.error("Could not list {}", folder, e);
		}
		return sources;
	}
}
