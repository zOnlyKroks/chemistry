package de.zonlykroks.chemistry.api.event;

import de.zonlykroks.chemistry.Chemistry;

import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/**
 * Events about the radiation dose players receive.
 */
public final class RadiationEvents {
	/**
	 * Phase of {@link #MODIFY_DOSE} for protection, like radiation suits, that scales the dose down.
	 * It runs after {@link Event#DEFAULT_PHASE}, where sources add to the dose.
	 */
	public static final Identifier PROTECTION_PHASE = Chemistry.id("protection");

	/**
	 * Modifies the dose a player receives from radioactive items in their inventory, before lead plate shielding.
	 * Each listener gets the dose the previous one returned. Add extra sources in {@link Event#DEFAULT_PHASE},
	 * reduce it in {@link #PROTECTION_PHASE}.
	 *
	 * <pre>{@code
	 * RadiationEvents.MODIFY_DOSE.register(RadiationEvents.PROTECTION_PHASE,
	 *     (dose, player) -> hasHazmatSuit(player) ? dose * 0.25 : dose);
	 * }</pre>
	 */
	public static final Event<ModifyDose> MODIFY_DOSE = EventFactory.createWithPhases(ModifyDose.class,
		EventFactory.invoker(ModifyDose.class, EventFactory.Behavior.CHAIN, EventFactory.ExceptionHandling.PROPAGATE),
		Event.DEFAULT_PHASE, PROTECTION_PHASE);

	private RadiationEvents() {
	}

	@FunctionalInterface
	public interface ModifyDose {
		/**
		 * @param dose   the dose so far, compared with the doses in {@link de.zonlykroks.chemistry.config.ChemistryConfig.Radiation}, 1 by default causing weakness
		 * @param player the player
		 * @return the new dose
		 */
		double modifyDose(double dose, Player player);
	}
}
