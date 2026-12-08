package de.zonlykroks.chemistry.api.event;

import org.jspecify.annotations.Nullable;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/**
 * Events about the fuels burnt by the gas turbine.
 */
public final class FuelEvents {
	/**
	 * Asked for the energy one unit (one bucket) of a substance yields when burnt.
	 * The first listener to return a non-{@code null} value decides; a value of {@code 0} or less makes the substance
	 * no fuel at all. When every listener returns {@code null}, the built-in enthalpy of combustion is used.
	 *
	 * <pre>{@code
	 * FuelEvents.ENERGY_PER_UNIT.register(substance -> substance.equals("butane") ? 28_770 : null);
	 * }</pre>
	 */
	public static final Event<EnergyPerUnit> ENERGY_PER_UNIT = EventFactory.create(EnergyPerUnit.class, EventFactory.Behavior.FIRST_NON_NULL);

	private FuelEvents() {
	}

	@FunctionalInterface
	public interface EnergyPerUnit {
		/**
		 * @param substanceId the id of the substance, like {@code "methane"}
		 * @return the energy per unit, or {@code null} to let the next listener or the built-in table decide
		 */
		@Nullable Integer energyPerUnit(String substanceId);
	}
}
