package de.zonlykroks.chemistry.api.event;

import de.zonlykroks.chemistry.Chemistry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class RadiationEvents {
	// Runs after the default phase. Add dose sources in the default phase, reduce the dose (hazmat suits etc.) here.
	public static final Identifier PROTECTION_PHASE = Chemistry.id("protection");

	/**
	 * Changes the dose a player gets from their inventory, before lead plate shielding is applied.
	 * Each listener gets what the previous one returned.
	 */
	public static final Event<ModifyDose> MODIFY_DOSE = EventFactory.createWithPhases(ModifyDose.class,
		EventFactory.invoker(ModifyDose.class, EventFactory.Behavior.CHAIN, EventFactory.ExceptionHandling.PROPAGATE),
		Event.DEFAULT_PHASE, PROTECTION_PHASE);

	private RadiationEvents() {
	}

	@FunctionalInterface
	public interface ModifyDose {
		double modifyDose(double dose, Player player);
	}
}
