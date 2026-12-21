package de.zonlykroks.chemistry.transfer;

import org.jspecify.annotations.Nullable;

public final class StorageUtil {
	private static final int MAX_ATTEMPTS = 3;

	private StorageUtil() {
	}

	public static <T> long move(Storage<T> from, Storage<T> to, long maxAmount, TransactionContext transaction) {
		if (!from.supportsExtraction() || !to.supportsInsertion()) {
			return 0;
		}
		long moved = 0;
		for (SingleSlotStorage<T> slot : from.slots()) {
			if (moved >= maxAmount) {
				break;
			}
			if (!slot.isResourceBlank()) {
				moved += moveSlot(slot, to, slot.getResource(), maxAmount - moved, transaction);
			}
		}
		return moved;
	}

	// NeoForge only moves whole mB
	private static <T> long moveSlot(SingleSlotStorage<T> from, Storage<T> to, T resource, long maxAmount, TransactionContext transaction) {
		long amount;
		try (Transaction probe = transaction.openNested()) {
			amount = from.extract(resource, maxAmount, probe);
		}
		for (int attempt = 0; attempt < MAX_ATTEMPTS && amount > 0; attempt++) {
			try (Transaction nested = transaction.openNested()) {
				long inserted = to.insert(resource, amount, nested);
				long extracted = from.extract(resource, inserted, nested);
				if (inserted == extracted) {
					nested.commit();
					return inserted;
				}
				amount = extracted;
			}
		}
		return 0;
	}

	public static <T> @Nullable T findStoredResource(Storage<T> storage) {
		for (SingleSlotStorage<T> slot : storage.slots()) {
			if (!slot.isResourceBlank()) {
				return slot.getResource();
			}
		}
		return null;
	}
}
