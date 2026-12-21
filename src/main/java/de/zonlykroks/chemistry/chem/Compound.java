package de.zonlykroks.chemistry.chem;

import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;

public record Compound(
	String id,
	String displayName,
	String formula,
	MatterState state,
	int color,
	Map<String, Integer> atoms,
	Optional<OreSpec> ore,
	String oreName,
	OptionalDouble formationEnthalpy,
	OptionalDouble gasFormationEnthalpy,
	OptionalDouble boilingPoint,
	boolean alloy,
	Map<String, Integer> components,
	Optional<Separation> separation,
	// e.g. "minecraft:glass", used instead of registering a dust
	Optional<String> item
) implements Substance {
	public Compound {
		oreName = oreName == null ? displayName : oreName;
	}
}
