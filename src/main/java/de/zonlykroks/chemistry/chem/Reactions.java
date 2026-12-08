package de.zonlykroks.chemistry.chem;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * The reactions in play: the built-in ones, changed by datapacks ({@code data/<namespace>/chemistry/reactions})
 * and by the config folder ({@code config/chemistry/reactions}), minus the ones the config disables.
 *
 * <p>The server sets them on every datapack (re)load, and sends them to clients, which show them in the recipe viewer.
 * Until then the built-in reactions apply.
 */
public final class Reactions {
	private static final List<Runnable> CHANGE_LISTENERS = new CopyOnWriteArrayList<>();

	private static volatile Map<String, Reaction> current;

	private Reactions() {
	}

	public static Collection<Reaction> all() {
		return map().values();
	}

	public static Optional<Reaction> byId(String id) {
		return Optional.ofNullable(map().get(id));
	}

	private static Map<String, Reaction> map() {
		Map<String, Reaction> reactions = current;
		if (reactions == null) {
			reactions = byId(ChemistryData.get().builtinReactions());
			current = reactions;
		}
		return reactions;
	}

	/**
	 * Replaces the reactions in play.
	 */
	public static void set(Collection<Reaction> reactions) {
		current = byId(reactions);
		CHANGE_LISTENERS.forEach(Runnable::run);
	}

	/**
	 * Goes back to the built-in reactions, like when a client leaves a server.
	 */
	public static void reset() {
		set(ChemistryData.get().builtinReactions());
	}

	/**
	 * Runs {@code listener} whenever the reactions change, to drop anything derived from them.
	 */
	public static void onChange(Runnable listener) {
		CHANGE_LISTENERS.add(listener);
	}

	private static Map<String, Reaction> byId(Collection<Reaction> reactions) {
		Map<String, Reaction> map = new LinkedHashMap<>();
		reactions.forEach(reaction -> map.put(reaction.id(), reaction));
		return Collections.unmodifiableMap(map);
	}
}
