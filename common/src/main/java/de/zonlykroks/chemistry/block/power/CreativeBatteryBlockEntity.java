package de.zonlykroks.chemistry.block.power;

import de.zonlykroks.chemistry.block.ServerTicking;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.transfer.EnergyStorage;
import de.zonlykroks.chemistry.transfer.TransactionContext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CreativeBatteryBlockEntity extends BlockEntity implements ServerTicking {
	private static final long PUSH_RATE = 1_000_000;

	public static final EnergyStorage SOURCE = new EnergyStorage() {
		@Override
		public boolean supportsInsertion() {
			return false;
		}

		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			return 0;
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			return maxAmount;
		}

		@Override
		public long getAmount() {
			return Long.MAX_VALUE;
		}

		@Override
		public long getCapacity() {
			return Long.MAX_VALUE;
		}
	};

	public CreativeBatteryBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().creativeBatteryType(), pos, state);
	}

	@Override
	public void serverTick(Level level, BlockPos pos, BlockState state) {
		EnergyPush.toNeighbours(level, pos, SOURCE, PUSH_RATE);
	}
}
