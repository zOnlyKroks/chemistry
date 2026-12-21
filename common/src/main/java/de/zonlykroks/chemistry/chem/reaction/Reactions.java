package de.zonlykroks.chemistry.chem.reaction;

import de.zonlykroks.chemistry.chem.ChemistryData;

import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;

// Built-in reactions plus whatever datapacks / the config folder add. Set by ReactionLoader on the server,
// by ClientSync on the client.
public final class Reactions {
	private static final List<Runnable> LISTENERS = new CopyOnWriteArrayList<>();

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
		if (current == null) {
			current = toMap(ChemistryData.get().builtinReactions());
		}
		return current;
	}

	public static void set(Collection<Reaction> reactions) {
		current = toMap(reactions);
		LISTENERS.forEach(Runnable::run);
	}

	public static void reset() {
		set(ChemistryData.get().builtinReactions());
	}

	public static void onChange(Runnable listener) {
		LISTENERS.add(listener);
	}

	private static Map<String, Reaction> toMap(Collection<Reaction> reactions) {
		Map<String, Reaction> map = new LinkedHashMap<>();
		reactions.forEach(reaction -> map.put(reaction.id(), reaction));
		return Collections.unmodifiableMap(map);
	}
}
