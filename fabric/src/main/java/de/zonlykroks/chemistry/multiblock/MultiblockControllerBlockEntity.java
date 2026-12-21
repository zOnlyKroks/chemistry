package de.zonlykroks.chemistry.multiblock;

import de.zonlykroks.chemistry.block.machine.reactor.ReactorBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class MultiblockControllerBlockEntity extends ReactorBlockEntity {
	private boolean assembled;

	protected MultiblockControllerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	protected abstract int scanIntervalTicks();

	protected abstract boolean scanStructure(Level level, BlockPos pos);

	public boolean isAssembled() {
		return assembled;
	}

	@Override
	public final void serverTick(Level level, BlockPos pos, BlockState state) {
		if (level.getGameTime() % scanIntervalTicks() == 0) {
			boolean now = scanStructure(level, pos);
			if (now != assembled) {
				assembled = now;
				setChanged();
			}
		}
		tickMultiblock(level, pos, state);
	}

	protected void tickMultiblock(Level level, BlockPos pos, BlockState state) {
		super.serverTick(level, pos, state);
	}
}
