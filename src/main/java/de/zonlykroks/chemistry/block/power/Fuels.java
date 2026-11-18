package de.zonlykroks.chemistry.block.power;

import java.util.Map;
import java.util.Optional;

public final class Fuels {
	// Standard enthalpy of combustion per unit of substance in kJ. Hydrogen counts per atom (one unit is half an H2 molecule).
	private static final Map<String, Integer> KILOJOULES_PER_UNIT = Map.of(
		"hydrogen", 143,
		"methane", 890,
		"propane", 2220,
		"ethanol", 1367,
		"methanol", 726,
		"carbon_monoxide", 283,
		"ethylene", 1411,
		"acetylene", 1301,
		"ammonia", 316,
		"hydrogen_sulfide", 518
	);

	public static final int ENERGY_PER_KILOJOULE = 10;

	private Fuels() {
	}

	public static Optional<Integer> energyPerUnit(String substanceId) {
		return Optional.ofNullable(KILOJOULES_PER_UNIT.get(substanceId)).map(kilojoules -> kilojoules * ENERGY_PER_KILOJOULE);
	}
}
