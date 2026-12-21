package de.zonlykroks.chemistry.transfer;

import java.util.List;

public interface SingleSlotStorage<T> extends Storage<T> {
	T getResource();

	boolean isResourceBlank();

	long getAmount();

	long getCapacity();

	default boolean accepts(T resource) {
		return supportsInsertion();
	}

	@Override
	default List<? extends SingleSlotStorage<T>> slots() {
		return List.of(this);
	}
}
