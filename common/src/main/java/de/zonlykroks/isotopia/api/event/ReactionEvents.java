package de.zonlykroks.isotopia.api.event;

import de.zonlykroks.isotopia.Isotopia;
import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.kroklib.event.Event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class ReactionEvents {
	/**
	 * Fired before a reactor runs a reaction. Return false to skip it, the reactor moves on to the next one.
	 */
	public static final Event<AllowReaction> ALLOW = new Event<>(listeners -> (level, pos, reaction) -> {
		for (AllowReaction listener : listeners) {
			if (!listener.allowReaction(level, pos, reaction)) {
				return false;
			}
		}
		return true;
	});

	/**
	 * Fired after a reaction ran. Exceptions get logged so a broken listener can't stall the reactor.
	 */
	public static final Event<AfterReaction> AFTER = new Event<>(listeners -> (level, pos, reaction) -> {
		for (AfterReaction listener : listeners) {
			try {
				listener.afterReaction(level, pos, reaction);
			} catch (Exception e) {
				Isotopia.LOGGER.error("A listener failed after the reaction {}", reaction.id(), e);
			}
		}
	});

	private ReactionEvents() {
	}

	@FunctionalInterface
	public interface AllowReaction {
		boolean allowReaction(Level level, BlockPos pos, Reaction reaction);
	}

	@FunctionalInterface
	public interface AfterReaction {
		void afterReaction(Level level, BlockPos pos, Reaction reaction);
	}
}
