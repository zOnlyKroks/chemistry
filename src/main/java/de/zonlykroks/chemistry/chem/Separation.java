package de.zonlykroks.chemistry.chem;

import de.zonlykroks.chemistry.chem.reaction.ReactionType;

import com.google.gson.JsonObject;

public record Separation(ReactionType type, String method, int minKelvin, int maxKelvin) {
	public static Separation parse(JsonObject json) {
		ReactionType type = switch (json.get("machine").getAsString()) {
			case "ore_separator" -> ReactionType.ORE_SEPARATION;
			case "distillation_column" -> ReactionType.DISTILLATION;
			default -> throw new IllegalStateException("Unknown separation machine " + json.get("machine").getAsString());
		};
		return new Separation(
			type,
			json.get("method").getAsString(),
			json.has("min_temperature") ? json.get("min_temperature").getAsInt() : 0,
			json.has("max_temperature") ? json.get("max_temperature").getAsInt() : Integer.MAX_VALUE
		);
	}
}
