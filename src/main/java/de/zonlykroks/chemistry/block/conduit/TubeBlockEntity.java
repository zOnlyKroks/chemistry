package de.zonlykroks.chemistry.block.conduit;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;

public class TubeBlockEntity extends ConduitBlockEntity {
	private static final long CAPACITY = 2 * FluidConstants.BUCKET;
	private static final long RATE = FluidConstants.BUCKET / 4;

	private final SingleFluidStorage buffer = SingleFluidStorage.withFixedCapacity(CAPACITY, this::setChanged);

	public TubeBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().tube().type(), pos, state);
	}

	private Storage<FluidVariant> storageAt(Direction direction) {
		return FluidStorage.SIDED.find(level, worldPosition.relative(direction), direction.getOpposite());
	}

	@Override
	protected boolean hasStorageAt(Direction direction) {
		return storageAt(direction) != null;
	}

	@Override
	protected void pullFrom(Direction direction) {
		move(storageAt(direction), buffer, RATE);
	}

	@Override
	protected void pushTo(Direction direction) {
		move(buffer, storageAt(direction), RATE);
	}

	@Override
	protected void balanceWith(ConduitBlockEntity other) {
		SingleFluidStorage otherBuffer = ((TubeBlockEntity) other).buffer;
		if (buffer.getAmount() > otherBuffer.getAmount()) {
			move(buffer, otherBuffer, Math.min(RATE, (buffer.getAmount() - otherBuffer.getAmount()) / 2));
		}
	}

	private static void move(Storage<FluidVariant> from, Storage<FluidVariant> to, long amount) {
		if (from == null || to == null || amount <= 0) {
			return;
		}
		try (Transaction transaction = Transaction.openOuter()) {
			if (StorageUtil.move(from, to, variant -> true, amount, transaction) > 0) {
				transaction.commit();
			}
		}
	}

	@Override
	protected void saveBuffer(ValueOutput output) {
		buffer.writeValue(output.child("buffer"));
	}

	@Override
	protected void loadBuffer(ValueInput input) {
		buffer.readValue(input.childOrEmpty("buffer"));
	}
}
