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
	// a vanilla item this substance is, e.g. "minecraft:glass": no dust of its own then, reactions use the vanilla item
	Optional<String> item
) implements Substance {
	public Compound {
		oreName = oreName == null ? displayName : oreName;
	}
}
