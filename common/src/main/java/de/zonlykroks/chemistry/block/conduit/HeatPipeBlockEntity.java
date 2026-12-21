package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.block.thermal.ThermalStorage;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.BlockLookup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class HeatPipeBlockEntity extends ConduitBlockEntity {
	private static final double CAPACITY_KJ_PER_K = 2.0;
	private static final double CONDUCTANCE = 0.4;
	private static final double LOSS_CONDUCTANCE = 0.0015;

	private final ThermalStorage thermal = new ThermalStorage(CAPACITY_KJ_PER_K);

	public HeatPipeBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().heatPipe().type(), pos, state);
	}

	private ThermalStorage bodyAt(Direction direction) {
		return BlockLookup.THERMAL.find(level, worldPosition.relative(direction), direction.getOpposite());
	}

	@Override
	protected boolean hasStorageAt(Direction direction) {
		return bodyAt(direction) != null;
	}

	@Override
	protected boolean connectsToStorage() {
		return true;
	}

	@Override
	protected void contactWith(Direction direction) {
		ThermalStorage body = bodyAt(direction);
		if (body != null) {
			thermal.conductTo(body, CONDUCTANCE, true, true);
		}
	}

	@Override
	protected void pullFrom(Direction direction) {
		ThermalStorage body = bodyAt(direction);
		if (body != null) {
			body.conductTo(thermal, CONDUCTANCE, true, false);
		}
	}

	@Override
	protected void pushTo(Direction direction) {
		ThermalStorage body = bodyAt(direction);
		if (body != null) {
			thermal.conductTo(body, CONDUCTANCE, true, false);
		}
	}

	@Override
	protected void balanceWith(ConduitBlockEntity other) {
		thermal.conductTo(((HeatPipeBlockEntity) other).thermal, CONDUCTANCE, true, true);
	}

	@Override
	public void serverTick(Level tickLevel, BlockPos pos, BlockState state) {
		super.serverTick(tickLevel, pos, state);
		thermal.loseToAmbient(LOSS_CONDUCTANCE);
	}

	@Override
	protected void saveBuffer(ValueOutput output) {
		thermal.save(output, "kelvin");
	}

	@Override
	protected void loadBuffer(ValueInput input) {
		thermal.load(input, "kelvin");
	}
}
