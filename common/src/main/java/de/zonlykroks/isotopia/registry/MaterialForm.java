package de.zonlykroks.isotopia.registry;

import java.util.Locale;

public enum MaterialForm {
	DUST,
	INGOT,
	PLATE,
	CELL,
	ORE;

	public String prefix() {
		return name().toLowerCase(Locale.ROOT);
	}
}
