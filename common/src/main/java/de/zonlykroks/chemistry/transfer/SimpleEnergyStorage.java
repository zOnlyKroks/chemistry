package de.zonlykroks.chemistry.transfer;

public class SimpleEnergyStorage extends SnapshotParticipant<Long> implements EnergyStorage {
	public final long capacity;
	public long amount;

	private final long maxInsert;
	private final long maxExtract;

	public SimpleEnergyStorage(long capacity, long maxInsert, long maxExtract) {
		this.capacity = capacity;
		this.maxInsert = maxInsert;
		this.maxExtract = maxExtract;
	}

	@Override
	public long insert(long maxAmount, TransactionContext transaction) {
		long inserted = Math.min(maxInsert, Math.min(maxAmount, capacity - amount));
		if (inserted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		amount += inserted;
		return inserted;
	}

	@Override
	public long extract(long maxAmount, TransactionContext transaction) {
		long extracted = Math.min(maxExtract, Math.min(maxAmount, amount));
		if (extracted <= 0) {
			return 0;
		}
		updateSnapshots(transaction);
		amount -= extracted;
		return extracted;
	}

	@Override
	public boolean supportsInsertion() {
		return maxInsert > 0;
	}

	@Override
	public boolean supportsExtraction() {
		return maxExtract > 0;
	}

	@Override
	public long getAmount() {
		return amount;
	}

	@Override
	public long getCapacity() {
		return capacity;
	}

	@Override
	protected Long createSnapshot() {
		return amount;
	}

	@Override
	protected void readSnapshot(Long snapshot) {
		amount = snapshot;
	}
}
