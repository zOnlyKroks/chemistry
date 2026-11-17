package de.zonlykroks.chemistry.chem;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

public record Element(
	int atomicNumber,
	String symbol,
	String displayName,
	String category,
	MatterState state,
	boolean metal,
	Optional<OreSpec> ore,
	boolean radioactive,
	int color,
	OptionalDouble gasFormationEnthalpy,
	OptionalDouble boilingPoint
) implements Substance {
	@Override
	public String id() {
		return displayName.toLowerCase(Locale.ROOT);
	}

	@Override
	public Map<String, Integer> atoms() {
		return Map.of(symbol, 1);
	}

	@Override
	public OptionalDouble formationEnthalpy() {
		return OptionalDouble.of(0.0);
	}

	@Override
	public String formula() {
		return symbol;
	}
}
