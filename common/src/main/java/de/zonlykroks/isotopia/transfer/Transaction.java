package de.zonlykroks.isotopia.transfer;

import de.zonlykroks.isotopia.platform.Platform;

public interface Transaction extends TransactionContext, AutoCloseable {
	static Transaction openOuter() {
		return Platform.get().openTransaction();
	}

	void commit();

	@Override
	void close();
}
