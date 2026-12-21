package de.zonlykroks.chemistry.chem.reaction;

import java.util.Locale;

public enum ReactionType {
	THERMAL,
	ELECTROLYSIS,
	ORE_SEPARATION,
	DISTILLATION,
	ACCELERATOR,
	ISOTOPE_SEPARATION,
	DECAY,
	FISSION;

	public static ReactionType parse(String value) {
		return valueOf(value.toUpperCase(Locale.ROOT));
	}
}
