package de.zonlykroks.chemistry.transfer;

import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public abstract class SingleFluidStorage extends SnapshotParticipant<SingleFluidStorage.Contents> implements SingleSlotStorage<FluidVariant> {
	public FluidVariant variant = FluidVariant.blank();
	public long amount;

	public record Contents(FluidVariant variant, long amount) {
	}

	public static SingleFluidStorage withFixedCapacity(long capacity, Runnable onChange) {
		return new SingleFluidStorage() {
			@Override
			protected long getCapacity(FluidVariant variant) {
				return capacity;
			}

			@Override
			protected void onFinalCommit() {
				onChange.run();
			}
		};
	}

	protected abstract long getCapacity(FluidVariant variant);

	protected boolean canInsert(FluidVariant variant) {
		return true;
	}

	protected boolean canExtract(FluidVariant variant) {
		return true;
	}

	@Override
	public long insert(FluidVariant resource, long maxAmount, TransactionContext transaction) {
		if (resource.isBlank() || !(variant.isBlank() || variant.equals(resource)) || !canInsert(resource)) {
			return 0;
		}
		long inserted = Math.min(maxAmount, getCapacity(resource) - amount);
		if (inserted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		variant = resource;
		amount += inserted;
		return inserted;
	}

	@Override
	public long extract(FluidVariant resource, long maxAmount, TransactionContext transaction) {
		if (resource.isBlank() || !variant.equals(resource) || !canExtract(resource)) {
			return 0;
		}
		long extracted = Math.min(maxAmount, amount);
		if (extracted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		amount -= extracted;
		if (amount == 0) {
			variant = FluidVariant.blank();
		}
		return extracted;
	}

	@Override
	public boolean accepts(FluidVariant resource) {
		return canInsert(resource);
	}

	@Override
	public FluidVariant getResource() {
		return variant;
	}

	@Override
	public boolean isResourceBlank() {
		return variant.isBlank();
	}

	@Override
	public long getAmount() {
		return amount;
	}

	@Override
	public long getCapacity() {
		return getCapacity(variant);
	}

	@Override
	protected Contents createSnapshot() {
		return new Contents(variant, amount);
	}

	@Override
	protected void readSnapshot(Contents snapshot) {
		variant = snapshot.variant();
		amount = snapshot.amount();
	}

	public void writeValue(ValueOutput output) {
		output.store("variant", FluidVariant.CODEC, variant);
		output.putLong("amount", amount);
	}

	public void readValue(ValueInput input) {
		variant = input.read("variant", FluidVariant.CODEC).orElse(FluidVariant.blank());
		amount = input.getLongOr("amount", 0L);
	}
}
