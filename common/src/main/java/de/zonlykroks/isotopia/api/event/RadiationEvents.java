package de.zonlykroks.isotopia.api.event;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.kroklib.event.Event;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

public final class RadiationEvents {
	// Runs after the default phase. Add dose sources in the default phase, reduce the dose (hazmat suits etc.) here.
	public static final Identifier PROTECTION_PHASE = Isotopia.id("protection");

	/**
	 * Changes the dose a player gets from their inventory, before lead plate shielding is applied.
	 * Each listener gets what the previous one returned.
	 */
	public static final Event<ModifyDose> MODIFY_DOSE = new Event<>(listeners -> (dose, player) -> {
		double modified = dose;
		for (ModifyDose listener : listeners) {
			modified = listener.modifyDose(modified, player);
		}
		return modified;
	}, Event.DEFAULT_PHASE, PROTECTION_PHASE);

	private RadiationEvents() {
	}

	@FunctionalInterface
	public interface ModifyDose {
		double modifyDose(double dose, Player player);
	}
}
