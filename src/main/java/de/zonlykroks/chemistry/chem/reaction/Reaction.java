package de.zonlykroks.chemistry.chem.reaction;

import java.util.Map;
import java.util.List;

public record Reaction(
	String id,
	Map<String, Integer> inputs,
	Map<String, Integer> outputs,
	int temperatureKelvin,
	int maxTemperatureKelvin,
	int minPressureBar,
	List<String> catalysts,
	ReactionType type
) {
}
