package de.zonlykroks.isotopia.fluid;

import de.zonlykroks.isotopia.transfer.FluidVariant;
import de.zonlykroks.isotopia.transfer.SingleFluidStorage;

public final class ProducerTank extends SingleFluidStorage {
	private final long capacity;
	private final Runnable onChange;

	public ProducerTank(long capacity, Runnable onChange) {
		this.capacity = capacity;
		this.onChange = onChange;
	}

	public void produce(FluidVariant variant, long amount) {
		if (Tanks.fill(this, variant, amount) > 0) {
			onChange.run();
		}
	}

	@Override
	protected long getCapacity(FluidVariant variant) {
		return capacity;
	}

	@Override
	protected boolean canInsert(FluidVariant variant) {
		return false;
	}

	@Override
	protected void onFinalCommit() {
		onChange.run();
	}
}
