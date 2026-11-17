package de.zonlykroks.chemistry.registry;

public enum MaterialForm {
	DUST,
	INGOT,
	PLATE,
	CELL,
	ORE;

	public String prefix() {
		return name().toLowerCase(java.util.Locale.ROOT);
	}
}
