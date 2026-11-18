package de.zonlykroks.chemistry.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.fluid.base.SingleFluidStorage;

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
