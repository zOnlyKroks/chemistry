package de.zonlykroks.chemistry.transfer;

import de.zonlykroks.chemistry.platform.Platform;

import java.util.function.Consumer;

public abstract class SnapshotParticipant<T> {
	private final Consumer<TransactionContext> journal = Platform.get().createJournal(this::createSnapshot, this::readSnapshot, this::onFinalCommit);

	protected abstract T createSnapshot();

	protected abstract void readSnapshot(T snapshot);

	protected void onFinalCommit() {
	}

	protected final void updateSnapshots(TransactionContext transaction) {
		journal.accept(transaction);
	}
}
