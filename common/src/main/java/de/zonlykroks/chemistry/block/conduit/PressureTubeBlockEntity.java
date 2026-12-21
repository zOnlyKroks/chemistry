package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.block.pressure.PressureConsumer;
import de.zonlykroks.chemistry.block.pressure.PressureSource;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.BlockLookup;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class PressureTubeBlockEntity extends ConduitBlockEntity {
	private static final double AMBIENT_BAR = 1.0;
	private static final double INTAKE_FRACTION = 0.5;
	private static final double DIFFUSION_FRACTION = 0.25;
	private static final double LEAK_FRACTION_PER_TICK = 0.01;

	private double pressure = AMBIENT_BAR;

	public PressureTubeBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().pressureTube().type(), pos, state);
	}

	// only CONNECT and INSERT sides give pressure
	public @Nullable PressureSource sourceFor(@Nullable Direction side) {
		if (side == null) {
			return null;
		}
		ConduitMode mode = mode(side);
		return mode == ConduitMode.CONNECT || mode == ConduitMode.INSERT ? () -> (int) Math.round(pressure) : null;
	}

	private @Nullable PressureSource sourceAt(Direction direction) {
		return BlockLookup.PRESSURE.find(level, worldPosition.relative(direction), direction.getOpposite());
	}

	@Override
	protected boolean hasStorageAt(Direction direction) {
		return sourceAt(direction) != null || level.getBlockEntity(worldPosition.relative(direction)) instanceof PressureConsumer;
	}

	@Override
	protected boolean connectsToStorage() {
		return true;
	}

	@Override
	protected void contactWith(Direction direction) {
		pullFrom(direction);
	}

	@Override
	protected void pullFrom(Direction direction) {
		PressureSource source = sourceAt(direction);
		if (source != null && source.pressureBar() > pressure) {
			pressure += (source.pressureBar() - pressure) * INTAKE_FRACTION;
		}
	}

	@Override
	protected void pushTo(Direction direction) {
	}

	@Override
	protected void balanceWith(ConduitBlockEntity other) {
		PressureTubeBlockEntity tube = (PressureTubeBlockEntity) other;
		if (pressure > tube.pressure) {
			double flow = (pressure - tube.pressure) * DIFFUSION_FRACTION;
			pressure -= flow;
			tube.pressure += flow;
		}
	}

	@Override
	public void serverTick(Level tickLevel, BlockPos pos, BlockState state) {
		super.serverTick(tickLevel, pos, state);
		pressure = Math.max(AMBIENT_BAR, pressure - LEAK_FRACTION_PER_TICK * (pressure - AMBIENT_BAR));
	}

	@Override
	protected void saveBuffer(ValueOutput output) {
		output.putDouble("pressure", pressure);
	}

	@Override
	protected void loadBuffer(ValueInput input) {
		pressure = input.getDoubleOr("pressure", AMBIENT_BAR);
	}
}
