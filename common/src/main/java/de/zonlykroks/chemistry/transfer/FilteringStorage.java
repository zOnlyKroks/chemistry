package de.zonlykroks.chemistry.transfer;

import java.util.List;

public final class FilteringStorage {
	private FilteringStorage() {
	}

	public static <T> Storage<T> insertOnlyOf(Storage<T> storage) {
		return new Filtered<>(storage, true, false);
	}

	public static <T> Storage<T> extractOnlyOf(Storage<T> storage) {
		return new Filtered<>(storage, false, true);
	}

	private static class Filtered<T, S extends Storage<T>> implements Storage<T> {
		protected final S storage;
		private final boolean insert;
		private final boolean extract;

		private Filtered(S storage, boolean insert, boolean extract) {
			this.storage = storage;
			this.insert = insert;
			this.extract = extract;
		}

		@Override
		public long insert(T resource, long maxAmount, TransactionContext transaction) {
			return insert ? storage.insert(resource, maxAmount, transaction) : 0;
		}

		@Override
		public long extract(T resource, long maxAmount, TransactionContext transaction) {
			return extract ? storage.extract(resource, maxAmount, transaction) : 0;
		}

		@Override
		public boolean supportsInsertion() {
			return insert && storage.supportsInsertion();
		}

		@Override
		public boolean supportsExtraction() {
			return extract && storage.supportsExtraction();
		}

		@Override
		public List<? extends SingleSlotStorage<T>> slots() {
			return storage.slots().stream().map(slot -> new FilteredSlot<>(slot, insert, extract)).toList();
		}
	}

	private static final class FilteredSlot<T> extends Filtered<T, SingleSlotStorage<T>> implements SingleSlotStorage<T> {
		private FilteredSlot(SingleSlotStorage<T> slot, boolean insert, boolean extract) {
			super(slot, insert, extract);
		}

		@Override
		public T getResource() {
			return storage.getResource();
		}

		@Override
		public boolean isResourceBlank() {
			return storage.isResourceBlank();
		}

		@Override
		public long getAmount() {
			return storage.getAmount();
		}

		@Override
		public long getCapacity() {
			return storage.getCapacity();
		}

		@Override
		public boolean accepts(T resource) {
			return supportsInsertion() && storage.accepts(resource);
		}

		@Override
		public List<? extends SingleSlotStorage<T>> slots() {
			return List.of(this);
		}
	}
}
