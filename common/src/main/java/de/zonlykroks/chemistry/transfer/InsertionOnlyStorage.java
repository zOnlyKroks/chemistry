package de.zonlykroks.chemistry.transfer;

public interface InsertionOnlyStorage<T> extends SingleSlotStorage<T> {
	@Override
	default long extract(T resource, long maxAmount, TransactionContext transaction) {
		return 0;
	}

	@Override
	default boolean supportsExtraction() {
		return false;
	}

	@Override
	default boolean isResourceBlank() {
		return true;
	}

	@Override
	default long getAmount() {
		return 0;
	}

	@Override
	default long getCapacity() {
		return Long.MAX_VALUE;
	}
}
