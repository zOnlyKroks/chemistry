package de.zonlykroks.chemistry.chem;

import java.util.Locale;

public enum MatterState {
	SOLID,
	LIQUID,
	GAS;

	public static MatterState parse(String value) {
		return valueOf(value.toUpperCase(Locale.ROOT));
	}

	public boolean isFluid() {
		return this != SOLID;
	}
}
