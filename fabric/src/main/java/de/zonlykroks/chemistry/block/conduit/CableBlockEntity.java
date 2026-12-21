package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

import team.reborn.energy.api.EnergyStorage;
import team.reborn.energy.api.EnergyStorageUtil;
import team.reborn.energy.api.base.SimpleEnergyStorage;

public class CableBlockEntity extends StorageConduitBlockEntity<EnergyStorage> {
	private static final long CAPACITY = 2_000;
	private static final long RATE = 400;

	private final SimpleEnergyStorage buffer = new SimpleEnergyStorage(CAPACITY, RATE, RATE) {
		@Override
		protected void onFinalCommit() {
			setChanged();
		}
	};

	public CableBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().cable().type(), pos, state);
	}

	@Override
	protected EnergyStorage buffer() {
		return buffer;
	}

	@Override
	protected EnergyStorage storageAt(Direction direction) {
		return EnergyStorage.SIDED.find(level, worldPosition.relative(direction), direction.getOpposite());
	}

	@Override
	protected boolean accepts(EnergyStorage storage) {
		return storage.supportsInsertion();
	}

	@Override
	protected boolean gives(EnergyStorage storage) {
		return storage.supportsExtraction();
	}

	@Override
	protected void transfer(EnergyStorage from, EnergyStorage to) {
		move(from, to, RATE);
	}

	@Override
	protected void balanceWith(ConduitBlockEntity other) {
		SimpleEnergyStorage otherBuffer = ((CableBlockEntity) other).buffer;
		if (buffer.amount > otherBuffer.amount) {
			move(buffer, otherBuffer, Math.min(RATE, (buffer.amount - otherBuffer.amount) / 2));
		}
	}

	private static void move(EnergyStorage from, EnergyStorage to, long amount) {
		if (amount <= 0) {
			return;
		}
		try (Transaction transaction = Transaction.openOuter()) {
			if (EnergyStorageUtil.move(from, to, amount, transaction) > 0) {
				transaction.commit();
			}
		}
	}

	@Override
	protected void saveBuffer(ValueOutput output) {
		output.putLong("energy", buffer.amount);
	}

	@Override
	protected void loadBuffer(ValueInput input) {
		buffer.amount = Math.min(CAPACITY, input.getLongOr("energy", 0L));
	}
}
