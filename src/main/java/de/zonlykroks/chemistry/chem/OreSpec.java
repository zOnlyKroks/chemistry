package de.zonlykroks.chemistry.chem;

import com.google.gson.JsonObject;

public record OreSpec(int minY, int maxY, int veinSize, int veinsPerChunk) {
	public static OreSpec parse(JsonObject json) {
		return new OreSpec(
			json.get("min_y").getAsInt(),
			json.get("max_y").getAsInt(),
			json.get("size").getAsInt(),
			json.get("count").getAsInt()
		);
	}
}
