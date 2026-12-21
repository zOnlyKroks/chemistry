package de.zonlykroks.chemistry.transfer;

public interface EnergyStorage {
	long insert(long maxAmount, TransactionContext transaction);

	long extract(long maxAmount, TransactionContext transaction);

	long getAmount();

	long getCapacity();

	default boolean supportsInsertion() {
		return true;
	}

	default boolean supportsExtraction() {
		return true;
	}

	static long move(EnergyStorage from, EnergyStorage to, long maxAmount, TransactionContext transaction) {
		long available;
		try (Transaction probe = transaction.openNested()) {
			available = from.extract(maxAmount, probe);
		}
		if (available <= 0) {
			return 0;
		}
		try (Transaction nested = transaction.openNested()) {
			long inserted = to.insert(available, nested);
			if (inserted > 0 && from.extract(inserted, nested) == inserted) {
				nested.commit();
				return inserted;
			}
		}
		return 0;
	}
}
