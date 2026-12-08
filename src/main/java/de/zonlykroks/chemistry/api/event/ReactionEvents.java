package de.zonlykroks.chemistry.api.event;

import de.zonlykroks.chemistry.chem.Reaction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/**
 * Events fired by the reactor machines (chemical reactor, pressure reactor, electrolyzer, ore separator,
 * distillation column, isotope separator, decay chamber, particle accelerator) when they run a {@link Reaction}.
 * All of them fire on the server thread only.
 */
public final class ReactionEvents {
	/**
	 * Called before a reactor runs a reaction whose temperature, pressure and energy requirements are met.
	 * The first listener to return {@code false} stops the reaction from running here; the reactor then tries the next one.
	 */
	public static final Event<AllowReaction> ALLOW = EventFactory.create(AllowReaction.class, EventFactory.Behavior.STOP_ON_FALSE);

	/**
	 * Called after a reactor ran a reaction: its reactants are consumed and its products stored.
	 * A listener that throws is logged and skipped, so it cannot stall the reactor.
	 */
	public static final Event<AfterReaction> AFTER = EventFactory.create(AfterReaction.class, EventFactory.Behavior.INVOKE_ALL,
		EventFactory.ExceptionHandling.SUPPRESS_AND_LOG);

	private ReactionEvents() {
	}

	@FunctionalInterface
	public interface AllowReaction {
		/**
		 * @param level    the reactor's level
		 * @param pos      the reactor's position
		 * @param reaction the reaction about to run
		 * @return {@code false} to stop the reaction from running here
		 */
		boolean allowReaction(Level level, BlockPos pos, Reaction reaction);
	}

	@FunctionalInterface
	public interface AfterReaction {
		/**
		 * @param level    the reactor's level
		 * @param pos      the reactor's position
		 * @param reaction the reaction that ran
		 */
		void afterReaction(Level level, BlockPos pos, Reaction reaction);
	}
}
