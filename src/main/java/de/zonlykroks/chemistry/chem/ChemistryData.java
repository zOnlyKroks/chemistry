package de.zonlykroks.chemistry.chem;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.TreeMap;

public final class ChemistryData {
	private static final String BASE_PATH = "/chemistry_data/";

	private static ChemistryData instance;

	private final Map<String, Element> elements;
	private final Map<String, Compound> compounds;
	private final Map<String, Reaction> reactions;

	private ChemistryData(Map<String, Element> elements, Map<String, Compound> compounds, Map<String, Reaction> reactions) {
		this.elements = elements;
		this.compounds = compounds;
		this.reactions = reactions;
	}

	public static synchronized ChemistryData get() {
		if (instance == null) {
			instance = load();
		}
		return instance;
	}

	public Collection<Element> elements() {
		return elements.values();
	}

	public Collection<Compound> compounds() {
		return compounds.values();
	}

	public Collection<Reaction> reactions() {
		return reactions.values();
	}

	public Optional<Substance> substance(String id) {
		Element element = elements.get(id);
		if (element != null) {
			return Optional.of(element);
		}
		return Optional.ofNullable(compounds.get(id));
	}

	public Substance require(String id) {
		return substance(id).orElseThrow(() -> new IllegalStateException("Unknown substance " + id));
	}

	private static ChemistryData load() {
		Map<String, Element> elements = new LinkedHashMap<>();
		for (JsonElement entry : readArray("elements.json")) {
			Element element = parseElement(entry.getAsJsonObject());
			if (elements.put(element.id(), element) != null) {
				throw new IllegalStateException("Duplicate element " + element.id());
			}
		}

		Map<String, Compound> compounds = new LinkedHashMap<>();
		for (JsonElement entry : readArray("compounds.json")) {
			Compound compound = parseCompound(entry.getAsJsonObject(), elements, compounds);
			if (elements.containsKey(compound.id()) || compounds.put(compound.id(), compound) != null) {
				throw new IllegalStateException("Duplicate substance id " + compound.id());
			}
		}

		ChemistryData partial = new ChemistryData(elements, compounds, Map.of());
		Map<String, Reaction> reactions = new LinkedHashMap<>();
		for (Compound mixture : compounds.values()) {
			mixture.separation().ifPresent(separation -> {
				Reaction reaction = new Reaction("separate_" + mixture.id(), Map.of(mixture.id(), 1), mixture.components(),
					separation.minKelvin(), separation.maxKelvin(), 1, List.of(), separation.type());
				partial.validate(reaction);
				reactions.put(reaction.id(), reaction);
			});
		}
		for (JsonElement entry : readArray("reactions.json")) {
			Reaction reaction = parseReaction(entry.getAsJsonObject());
			partial.validate(reaction);
			if (reactions.put(reaction.id(), reaction) != null) {
				throw new IllegalStateException("Duplicate reaction " + reaction.id());
			}
		}

		return new ChemistryData(elements, compounds, reactions);
	}

	public OptionalDouble reactionEnthalpy(Reaction reaction, double kelvin) {
		OptionalDouble products = sideEnthalpy(reaction.outputs(), kelvin);
		OptionalDouble reactants = sideEnthalpy(reaction.inputs(), kelvin);
		return products.isPresent() && reactants.isPresent() ? OptionalDouble.of(products.getAsDouble() - reactants.getAsDouble()) : OptionalDouble.empty();
	}

	private OptionalDouble sideEnthalpy(Map<String, Integer> side, double kelvin) {
		double total = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			OptionalDouble enthalpy = substance(entry.getKey()).map(substance -> substance.formationEnthalpyAt(kelvin)).orElse(OptionalDouble.empty());
			if (enthalpy.isEmpty()) {
				return OptionalDouble.empty();
			}
			total += enthalpy.getAsDouble() * entry.getValue();
		}
		return OptionalDouble.of(total);
	}

	private static OptionalDouble optionalDouble(JsonObject json, String key) {
		return json.has(key) ? OptionalDouble.of(json.get(key).getAsDouble()) : OptionalDouble.empty();
	}

	private void validate(Reaction reaction) {
		Map<String, Integer> left = countAtoms(reaction, reaction.inputs());
		Map<String, Integer> right = countAtoms(reaction, reaction.outputs());
		if (!left.equals(right)) {
			throw new IllegalStateException("Reaction " + reaction.id() + " is not balanced: " + left + " -> " + right);
		}
		if (reaction.maxTemperatureKelvin() < reaction.temperatureKelvin()) {
			throw new IllegalStateException("Reaction " + reaction.id() + " has max_temperature below temperature");
		}
		for (String catalyst : reaction.catalysts()) {
			if (substance(catalyst).isEmpty()) {
				throw new IllegalStateException("Reaction " + reaction.id() + " has unknown catalyst " + catalyst);
			}
		}
	}

	private Map<String, Integer> countAtoms(Reaction reaction, Map<String, Integer> side) {
		Map<String, Integer> total = new TreeMap<>();
		side.forEach((id, amount) -> {
			Substance substance = substance(id).orElseThrow(
				() -> new IllegalStateException("Reaction " + reaction.id() + " references unknown substance " + id));
			substance.atoms().forEach((symbol, count) -> total.merge(symbol, count * amount, Integer::sum));
		});
		return total;
	}

	private static Element parseElement(JsonObject json) {
		return new Element(
			json.get("z").getAsInt(),
			json.get("symbol").getAsString(),
			json.get("name").getAsString(),
			json.get("category").getAsString(),
			MatterState.parse(json.get("state").getAsString()),
			json.get("metal").getAsBoolean(),
			parseOre(json),
			json.get("radioactive").getAsBoolean(),
			Integer.parseInt(json.get("color").getAsString(), 16),
			optionalDouble(json, "formation_enthalpy_gas"),
			optionalDouble(json, "boiling_point")
		);
	}

	private static Compound parseCompound(JsonObject json, Map<String, Element> elements, Map<String, Compound> earlier) {
		Map<String, Integer> components = json.has("components") ? parseAmounts(json.getAsJsonObject("components")) : Map.of();
		String formula;
		Map<String, Integer> atoms;
		OptionalDouble enthalpy;
		if (components.isEmpty()) {
			formula = json.get("formula").getAsString();
			atoms = FormulaParser.parse(formula);
			List<String> known = elements.values().stream().map(Element::symbol).toList();
			for (String symbol : atoms.keySet()) {
				if (!known.contains(symbol)) {
					throw new IllegalStateException("Compound " + formula + " uses unknown element " + symbol);
				}
			}
			enthalpy = optionalDouble(json, "formation_enthalpy");
		} else {
			atoms = new TreeMap<>();
			List<String> parts = new java.util.ArrayList<>();
			double total = 0;
			boolean known = true;
			for (Map.Entry<String, Integer> component : components.entrySet()) {
				Substance substance = elements.containsKey(component.getKey()) ? elements.get(component.getKey()) : earlier.get(component.getKey());
				if (substance == null) {
					throw new IllegalStateException("Mixture " + json.get("id").getAsString() + " uses unknown component " + component.getKey());
				}
				substance.atoms().forEach((symbol, count) -> atoms.merge(symbol, count * component.getValue(), Integer::sum));
				parts.add(component.getValue() + " " + substance.formula());
				if (substance.formationEnthalpy().isPresent()) {
					total += substance.formationEnthalpy().getAsDouble() * component.getValue();
				} else {
					known = false;
				}
			}
			formula = String.join(" + ", parts);
			enthalpy = known ? OptionalDouble.of(total) : OptionalDouble.empty();
		}
		return new Compound(
			json.get("id").getAsString(),
			json.get("name").getAsString(),
			formula,
			MatterState.parse(json.get("state").getAsString()),
			Integer.parseInt(json.get("color").getAsString(), 16),
			Map.copyOf(atoms),
			parseOre(json),
			json.has("ore_name") ? json.get("ore_name").getAsString() : null,
			enthalpy,
			optionalDouble(json, "formation_enthalpy_gas"),
			optionalDouble(json, "boiling_point"),
			json.has("alloy") && json.get("alloy").getAsBoolean(),
			Map.copyOf(components),
			json.has("separation") ? Optional.of(Separation.parse(json.getAsJsonObject("separation"))) : Optional.empty()
		);
	}

	private static Optional<OreSpec> parseOre(JsonObject json) {
		boolean present = json.has("ore") && !json.get("ore").isJsonNull();
		return present ? Optional.of(OreSpec.parse(json.getAsJsonObject("ore"))) : Optional.empty();
	}

	private static Reaction parseReaction(JsonObject json) {
		return new Reaction(
			json.get("id").getAsString(),
			parseAmounts(json.getAsJsonObject("inputs")),
			parseAmounts(json.getAsJsonObject("outputs")),
			json.get("temperature").getAsInt(),
			json.has("max_temperature") ? json.get("max_temperature").getAsInt() : Integer.MAX_VALUE,
			json.has("min_pressure") ? json.get("min_pressure").getAsInt() : 1,
			parseCatalysts(json),
			ReactionType.parse(json.get("type").getAsString())
		);
	}

	private static List<String> parseCatalysts(JsonObject json) {
		if (!json.has("catalyst")) {
			return List.of();
		}
		JsonElement catalyst = json.get("catalyst");
		if (catalyst.isJsonArray()) {
			List<String> ids = new java.util.ArrayList<>();
			catalyst.getAsJsonArray().forEach(entry -> ids.add(entry.getAsString()));
			return List.copyOf(ids);
		}
		return List.of(catalyst.getAsString());
	}

	private static Map<String, Integer> parseAmounts(JsonObject json) {
		Map<String, Integer> amounts = new LinkedHashMap<>();
		json.entrySet().forEach(entry -> amounts.put(entry.getKey(), entry.getValue().getAsInt()));
		return amounts;
	}

	private static JsonArray readArray(String file) {
		try (InputStream stream = ChemistryData.class.getResourceAsStream(BASE_PATH + file)) {
			if (stream == null) {
				throw new IllegalStateException("Missing resource " + BASE_PATH + file);
			}
			try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				return JsonParser.parseReader(reader).getAsJsonArray();
			}
		} catch (IOException e) {
			throw new IllegalStateException("Failed to read " + file, e);
		}
	}
}
