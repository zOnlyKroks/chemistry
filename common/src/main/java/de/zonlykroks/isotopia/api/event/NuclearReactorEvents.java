package de.zonlykroks.isotopia.api.event;

import de.zonlykroks.kroklib.event.Event;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public final class NuclearReactorEvents {
	/**
	 * Fired when a reactor hits its meltdown temperature. Return true to cancel the explosion.
	 * Note the reactor stays hot, so unless you cool it down this fires again next cycle.
	 */
	public static final Event<Meltdown> MELTDOWN = new Event<>(listeners -> (level, pos, explosionPower) -> {
		for (Meltdown listener : listeners) {
			if (listener.onMeltdown(level, pos, explosionPower)) {
				return true;
			}
		}
		return false;
	});

	private NuclearReactorEvents() {
	}

	@FunctionalInterface
	public interface Meltdown {
		boolean onMeltdown(Level level, BlockPos pos, float explosionPower);
	}
}
