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
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

// Extra composition rules from data/<ns>/chemistry/compositions and config/chemistry/compositions.
// Checked before the bundled ones. Tooltips are client side, so the client needs the pack.
public final class CompositionLoader extends SimplePreparableReloadListener<List<CompositionLoader.Source>> {
	public static final Identifier ID = Chemistry.id("compositions");

	private static final FileToIdConverter DATAPACK_FILES = FileToIdConverter.json("chemistry/compositions");

	public record Source(String name, JsonElement json) {
	}

	@Override
	protected List<Source> prepare(ResourceManager manager, ProfilerFiller profiler) {
		List<Source> sources = new ArrayList<>();
		DATAPACK_FILES.listMatchingResources(manager).entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.forEach(entry -> read(DATAPACK_FILES.fileToId(entry.getKey()).toString(), entry.getValue()).ifPresent(sources::add));
		sources.addAll(readConfigFolder());
		return sources;
	}

	@Override
	protected void apply(List<Source> sources, ResourceManager manager, ProfilerFiller profiler) {
		Compositions.setExtraRules(merge(sources));
	}

	// for clients on a remote server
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
