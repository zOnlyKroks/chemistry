package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.block.pressure.PressureConsumer;
import de.zonlykroks.chemistry.block.pressure.PressureSource;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.BlockLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PressureReactorBlockEntity extends ReactorBlockEntity implements PressureConsumer {
	public static final int VESSEL_RATING_BAR = 300;

	public PressureReactorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().pressureReactor().type(), pos, state);
	}

	@Override
	protected void tickPressure(Level level, BlockPos pos) {
		int supplied = AMBIENT_PRESSURE_BAR;
		for (Direction direction : Direction.values()) {
			PressureSource source = BlockLookup.PRESSURE.find(level, pos.relative(direction), direction.getOpposite());
			if (source != null) {
				supplied = Math.max(supplied, source.pressureBar());
			}
		}
		pressure = Math.min(supplied, VESSEL_RATING_BAR);
	}
}
