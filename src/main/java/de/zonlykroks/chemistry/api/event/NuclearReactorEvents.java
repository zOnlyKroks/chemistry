package de.zonlykroks.chemistry.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

/**
 * Events fired by the nuclear reactor multiblock, on the server thread.
 */
public final class NuclearReactorEvents {
	/**
	 * Called when an assembled reactor reaches its meltdown temperature, before it explodes.
	 * The first listener to return {@code true} handles the meltdown and the explosion does not happen.
	 *
	 * <p>A handled reactor stays as hot as it was: unless the listener cools it down or removes it,
	 * the event fires again on the next reactor cycle.
	 */
	public static final Event<Meltdown> MELTDOWN = EventFactory.create(Meltdown.class, EventFactory.Behavior.STOP_ON_TRUE);

	private NuclearReactorEvents() {
	}

	@FunctionalInterface
	public interface Meltdown {
		/**
		 * @param level          the reactor's level
		 * @param pos            the position of the reactor controller
		 * @param explosionPower the power of the explosion about to happen
		 * @return {@code true} if the meltdown was handled and the explosion must not happen
		 */
		boolean onMeltdown(Level level, BlockPos pos, float explosionPower);
	}
}
