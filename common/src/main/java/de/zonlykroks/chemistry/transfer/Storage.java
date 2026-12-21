package de.zonlykroks.chemistry.transfer;

import java.util.List;

public interface Storage<T> {
	long insert(T resource, long maxAmount, TransactionContext transaction);

	long extract(T resource, long maxAmount, TransactionContext transaction);

	List<? extends SingleSlotStorage<T>> slots();

	default boolean supportsInsertion() {
		return true;
	}

	default boolean supportsExtraction() {
		return true;
	}
}
