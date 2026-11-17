package de.zonlykroks.chemistry.block.thermal;

import de.zonlykroks.chemistry.heat.ThermalStorage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class HeatSource {
	public static final int AMBIENT_KELVIN = 298;
	public static final int FLAME_KELVIN = 800;
	public static final int LAVA_KELVIN = 1300;

	private static final double CONTACT_CONDUCTANCE = 0.6;
	private static final double SOURCE_CONDUCTANCE = 0.3;
	private static final double LOSS_CONDUCTANCE = 0.002;

	private HeatSource() {
	}

	public static void exchange(Level level, BlockPos pos, ThermalStorage body) {
		for (Direction direction : Direction.values()) {
			ThermalStorage neighbour = ThermalStorage.SIDED.find(level, pos.relative(direction), direction.getOpposite());
			if (neighbour != null) {
				body.conductTo(neighbour, CONTACT_CONDUCTANCE, true, true);
			}
		}
		fixedSourceBelow(level, pos).ifPresent(kelvin -> body.exchangeWithFixed(kelvin, SOURCE_CONDUCTANCE));
		body.loseToAmbient(LOSS_CONDUCTANCE);
	}

	private static java.util.OptionalInt fixedSourceBelow(Level level, BlockPos pos) {
		BlockState below = level.getBlockState(pos.below());
		if (below.is(Blocks.LAVA) || below.is(Blocks.MAGMA_BLOCK)) {
			return java.util.OptionalInt.of(LAVA_KELVIN);
		}
		if (below.is(Blocks.FIRE) || below.is(Blocks.SOUL_FIRE) || below.is(Blocks.CAMPFIRE) || below.is(Blocks.SOUL_CAMPFIRE)) {
			return java.util.OptionalInt.of(FLAME_KELVIN);
		}
		return java.util.OptionalInt.empty();
	}
}
