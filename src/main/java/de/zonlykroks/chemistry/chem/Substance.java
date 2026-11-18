package de.zonlykroks.chemistry.chem;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

public sealed interface Substance permits Element, Compound, Isotope {
	String id();

	String displayName();

	MatterState state();

	int color();

	Map<String, Integer> atoms();

	String formula();

	Optional<OreSpec> ore();

	OptionalDouble formationEnthalpy();

	OptionalDouble gasFormationEnthalpy();

	OptionalDouble boilingPoint();

	default OptionalDouble formationEnthalpyAt(double kelvin) {
		boolean boiled = boilingPoint().isPresent() && kelvin >= boilingPoint().getAsDouble();
		return boiled && gasFormationEnthalpy().isPresent() ? gasFormationEnthalpy() : formationEnthalpy();
	}

	// Dulong-Petit style estimate of 3R per atom, in kJ per mol and K.
	default double heatCapacity() {
		return atoms().values().stream().mapToInt(Integer::intValue).sum() * 0.025;
	}

	default String oreName() {
		return displayName();
	}

	default int argb() {
		return 0xFF000000 | color();
	}
}
