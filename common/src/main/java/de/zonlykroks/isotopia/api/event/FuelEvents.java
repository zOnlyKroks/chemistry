package de.zonlykroks.isotopia.api.event;

import de.zonlykroks.kroklib.event.Event;

import org.jspecify.annotations.Nullable;

public final class FuelEvents {
	/**
	 * Energy per bucket of a substance in the gas turbine. Return null to fall through to the built-in values,
	 * 0 or less to make it not burn at all.
	 */
	public static final Event<EnergyPerUnit> ENERGY_PER_UNIT = new Event<>(listeners -> substanceId -> {
		for (EnergyPerUnit listener : listeners) {
			Integer energy = listener.energyPerUnit(substanceId);
			if (energy != null) {
				return energy;
			}
		}
		return null;
	});

	private FuelEvents() {
	}

	@FunctionalInterface
	public interface EnergyPerUnit {
		@Nullable Integer energyPerUnit(String substanceId);
	}
}
