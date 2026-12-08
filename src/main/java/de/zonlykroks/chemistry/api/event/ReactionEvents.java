package de.zonlykroks.chemistry.api.event;

import de.zonlykroks.chemistry.chem.reaction.Reaction;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class ReactionEvents {
	/**
	 * Fired before a reactor runs a reaction. Return false to skip it, the reactor moves on to the next one.
	 */
	public static final Event<AllowReaction> ALLOW = EventFactory.create(AllowReaction.class, EventFactory.Behavior.STOP_ON_FALSE);

	/**
	 * Fired after a reaction ran. Exceptions get logged so a broken listener can't stall the reactor.
	 */
	public static final Event<AfterReaction> AFTER = EventFactory.create(AfterReaction.class, EventFactory.Behavior.INVOKE_ALL,
		EventFactory.ExceptionHandling.SUPPRESS_AND_LOG);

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
