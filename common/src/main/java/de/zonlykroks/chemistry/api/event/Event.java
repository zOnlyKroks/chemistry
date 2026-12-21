package de.zonlykroks.chemistry.api.event;

import de.zonlykroks.chemistry.Chemistry;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import net.minecraft.resources.Identifier;

public final class Event<T> {
	public static final Identifier DEFAULT_PHASE = Chemistry.id("default");

	private final Function<List<T>, T> combine;
	private final Map<Identifier, List<T>> phases = new LinkedHashMap<>();
	private volatile T invoker;

	Event(Function<List<T>, T> combine) {
		this(combine, DEFAULT_PHASE);
	}

	Event(Function<List<T>, T> combine, Identifier... phaseOrder) {
		this.combine = combine;
		for (Identifier phase : phaseOrder) {
			phases.put(phase, new ArrayList<>());
		}
		invoker = combine.apply(List.of());
	}

	public void register(T listener) {
		register(DEFAULT_PHASE, listener);
	}

	public synchronized void register(Identifier phase, T listener) {
		List<T> listeners = phases.get(phase);
		if (listeners == null) {
			throw new IllegalArgumentException("Unknown phase " + phase + ", expected one of " + phases.keySet());
		}
		listeners.add(listener);
		invoker = combine.apply(phases.values().stream().flatMap(List::stream).toList());
	}

	public T invoker() {
		return invoker;
	}
}
