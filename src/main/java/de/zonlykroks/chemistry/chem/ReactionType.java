package de.zonlykroks.chemistry.chem;

import java.util.Locale;

public enum ReactionType {
	THERMAL,
	ELECTROLYSIS,
	ORE_SEPARATION,
	DISTILLATION;

	public static ReactionType parse(String value) {
		return valueOf(value.toUpperCase(Locale.ROOT));
	}
}
