package de.zonlykroks.chemistry.api.event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.EventFactory;

public final class NuclearReactorEvents {
	/**
	 * Fired when a reactor hits its meltdown temperature. Return true to cancel the explosion.
	 * Note the reactor stays hot, so unless you cool it down this fires again next cycle.
	 */
	public static final Event<Meltdown> MELTDOWN = EventFactory.create(Meltdown.class, EventFactory.Behavior.STOP_ON_TRUE);

	private NuclearReactorEvents() {
	}

	@FunctionalInterface
	public interface Meltdown {
		boolean onMeltdown(Level level, BlockPos pos, float explosionPower);
	}
}
