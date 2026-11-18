package de.zonlykroks.chemistry.chem;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

public record Isotope(
	String id,
	String displayName,
	String symbol,
	int atomicNumber,
	int massNumber,
	MatterState state,
	boolean metal,
	int color,
	OptionalDouble abundance,
	OptionalDouble halfLifeSeconds,
	OptionalDouble gasFormationEnthalpy,
	OptionalDouble boilingPoint
) implements Substance {
	@Override
	public Map<String, Integer> atoms() {
		return Map.of(symbol, 1);
	}

	@Override
	public String formula() {
		return symbol + "-" + massNumber;
	}

	@Override
	public Optional<OreSpec> ore() {
		return Optional.empty();
	}

	@Override
	public OptionalDouble formationEnthalpy() {
		return OptionalDouble.of(0.0);
	}
}
