package de.zonlykroks.chemistry.transfer;

import de.zonlykroks.chemistry.platform.Platform;

public interface Transaction extends TransactionContext, AutoCloseable {
	static Transaction openOuter() {
		return Platform.get().openTransaction();
	}

	void commit();

	@Override
	void close();
}
