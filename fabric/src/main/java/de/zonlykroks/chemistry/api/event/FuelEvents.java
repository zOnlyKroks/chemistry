package de.zonlykroks.chemistry.api.event;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class FuelEvents {
	/**
	 * Energy per bucket of a substance in the gas turbine. Return null to fall through to the built-in values,
	 * 0 or less to make it not burn at all.
	 */
	public static final Event<EnergyPerUnit> ENERGY_PER_UNIT = EventFactory.create(EnergyPerUnit.class, EventFactory.Behavior.FIRST_NON_NULL);

	private FuelEvents() {
	}

	@FunctionalInterface
	public interface EnergyPerUnit {
		@Nullable Integer energyPerUnit(String substanceId);
	}
}
