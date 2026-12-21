package de.zonlykroks.chemistry.transfer;

import java.util.List;

public class CombinedStorage<T, S extends Storage<T>> implements Storage<T> {
	private final List<S> parts;

	public CombinedStorage(List<S> parts) {
		this.parts = parts;
	}

	@Override
	public long insert(T resource, long maxAmount, TransactionContext transaction) {
		long inserted = 0;
		for (S part : parts) {
			inserted += part.insert(resource, maxAmount - inserted, transaction);
			if (inserted == maxAmount) {
				break;
			}
		}
		return inserted;
	}

	@Override
	public long extract(T resource, long maxAmount, TransactionContext transaction) {
		long extracted = 0;
		for (S part : parts) {
			extracted += part.extract(resource, maxAmount - extracted, transaction);
			if (extracted == maxAmount) {
				break;
			}
		}
		return extracted;
	}

	@Override
	public List<? extends SingleSlotStorage<T>> slots() {
		return parts.stream().<SingleSlotStorage<T>>flatMap(part -> part.slots().stream()).toList();
	}

	@Override
	public boolean supportsInsertion() {
		return parts.stream().anyMatch(Storage::supportsInsertion);
	}

	@Override
	public boolean supportsExtraction() {
		return parts.stream().anyMatch(Storage::supportsExtraction);
	}
}
