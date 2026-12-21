package de.zonlykroks.chemistry.chem;

import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.chem.reaction.Reactions;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.TreeMap;

public final class ChemistryData {
	private static final String BASE_PATH = "/chemistry_data/";
	public static final String NEUTRON_SYMBOL = "n";

	private static ChemistryData instance;

	private final Map<String, Element> elements;
	private final Map<String, Isotope> isotopes;
	private final Map<String, Compound> compounds;
	private final Map<String, Reaction> builtinReactions;
	// symbol -> g/mol
	private final Map<String, Double> atomicWeights;

	private ChemistryData(Map<String, Element> elements, Map<String, Isotope> isotopes, Map<String, Compound> compounds, Map<String, Reaction> reactions) {
		this.elements = elements;
		this.isotopes = isotopes;
		this.compounds = compounds;
		this.builtinReactions = reactions;
		this.atomicWeights = atomicWeights(elements.values(), isotopes.values());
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

	public Collection<Isotope> isotopes() {
		return isotopes.values();
	}

	public Collection<Compound> compounds() {
		return compounds.values();
	}

	// only the bundled ones, use Reactions.all() for what's actually loaded
	public Collection<Reaction> builtinReactions() {
		return builtinReactions.values();
	}

	// Average mass number weighted by abundance, or the longest-lived isotope if nothing is stable.
	// Not the exact isotope masses, but within ~0.1%.
	public OptionalDouble atomicWeight(String symbol) {
		Double weight = atomicWeights.get(symbol);
		return weight == null ? OptionalDouble.empty() : OptionalDouble.of(weight);
	}

	public OptionalDouble molarMass(Substance substance) {
		if (substance instanceof Isotope isotope) {
			return OptionalDouble.of(isotope.massNumber());
		}
		double total = 0;
		for (Map.Entry<String, Integer> atom : substance.atoms().entrySet()) {
			OptionalDouble weight = atomicWeight(atom.getKey());
			if (weight.isEmpty()) {
				return OptionalDouble.empty();
			}
			total += weight.getAsDouble() * atom.getValue();
		}
		return total > 0 ? OptionalDouble.of(total) : OptionalDouble.empty();
	}

	private static Map<String, Double> atomicWeights(Collection<Element> elements, Collection<Isotope> isotopes) {
		Map<String, List<Isotope>> byElement = new LinkedHashMap<>();
		isotopes.forEach(isotope -> byElement.computeIfAbsent(isotope.symbol(), _ -> new ArrayList<>()).add(isotope));
		Map<String, Double> weights = new LinkedHashMap<>();
		weights.put(NEUTRON_SYMBOL, 1.0);
		for (Element element : elements) {
			List<Isotope> known = byElement.getOrDefault(element.symbol(), List.of());
			double abundance = known.stream().mapToDouble(isotope -> isotope.abundance().orElse(0)).sum();
			if (abundance > 0) {
				double mass = known.stream().mapToDouble(isotope -> isotope.massNumber() * isotope.abundance().orElse(0)).sum();
				weights.put(element.symbol(), mass / abundance);
				continue;
			}
			known.stream()
				.max(Comparator.comparingDouble(isotope -> isotope.halfLifeSeconds().orElse(0)))
				.ifPresent(longestLived -> weights.put(element.symbol(), (double) longestLived.massNumber()));
		}
		return Map.copyOf(weights);
	}

	public Optional<Substance> substance(String id) {
		Element element = elements.get(id);
		if (element != null) {
			return Optional.of(element);
		}
		Isotope isotope = isotopes.get(id);
		if (isotope != null) {
			return Optional.of(isotope);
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

		Map<String, Element> byName = elements;
		Map<String, Isotope> isotopes = new LinkedHashMap<>();
		for (JsonElement entry : readArray("isotopes.json")) {
			Isotope isotope = parseIsotope(entry.getAsJsonObject(), byName);
			if (isotopes.put(isotope.id(), isotope) != null) {
				throw new IllegalStateException("Duplicate isotope " + isotope.id());
			}
		}

		Map<String, Compound> compounds = new LinkedHashMap<>();
		for (JsonElement entry : readArray("compounds.json")) {
			Compound compound = parseCompound(entry.getAsJsonObject(), elements, isotopes, compounds);
			if (elements.containsKey(compound.id()) || compounds.put(compound.id(), compound) != null) {
				throw new IllegalStateException("Duplicate substance id " + compound.id());
			}
		}

		ChemistryData partial = new ChemistryData(elements, isotopes, compounds, Map.of());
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
		for (Reaction reaction : isotopeExchanges(elements.values(), isotopes.values(), reactions)) {
			partial.validate(reaction);
			reactions.put(reaction.id(), reaction);
		}

		return new ChemistryData(elements, isotopes, compounds, reactions);
	}

	// Adds blend/split reactions between isotopes and their element, otherwise most isotopes have no use.
	// Skipped if reactions.json already has one.
	private static List<Reaction> isotopeExchanges(Collection<Element> elements, Collection<Isotope> isotopes, Map<String, Reaction> reactions) {
		Map<String, Element> bySymbol = new HashMap<>();
		elements.forEach(element -> bySymbol.put(element.symbol(), element));
		Set<String> separable = new HashSet<>();
		reactions.values().stream()
			.filter(reaction -> reaction.type() == ReactionType.ISOTOPE_SEPARATION && reaction.inputs().size() == 1)
			.forEach(reaction -> separable.addAll(reaction.inputs().keySet()));

		List<Reaction> exchanges = new ArrayList<>();
		Map<String, Isotope> longestLived = new LinkedHashMap<>();
		for (Isotope isotope : isotopes) {
			Element element = bySymbol.get(isotope.symbol());
			if (element == null) {
				continue;
			}
			longestLived.merge(element.id(), isotope, (a, b) -> halfLife(b) > halfLife(a) ? b : a);
			if (!separable.contains(isotope.id())) {
				exchanges.add(exchange("blend_" + isotope.id(), isotope.id(), element.id()));
			}
		}
		longestLived.forEach((element, isotope) -> {
			if (!separable.contains(element)) {
				exchanges.add(exchange("enrich_" + isotope.id(), element, isotope.id()));
			}
		});
		exchanges.removeIf(reaction -> reactions.containsKey(reaction.id()));
		return exchanges;
	}

	private static double halfLife(Isotope isotope) {
		return isotope.halfLifeSeconds().orElse(Double.POSITIVE_INFINITY);
	}

	private static Reaction exchange(String id, String input, String output) {
		return new Reaction(id, Map.of(input, 1), Map.of(output, 1), 0, Integer.MAX_VALUE, 1, List.of(), ReactionType.ISOTOPE_SEPARATION);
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

	public int protons(Map<String, Integer> side) {
		int total = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			for (Map.Entry<String, Integer> atom : require(entry.getKey()).atoms().entrySet()) {
				total += atomicNumber(atom.getKey()) * atom.getValue() * entry.getValue();
			}
		}
		return total;
	}

	private int nucleons(Reaction reaction, Map<String, Integer> side) {
		int total = 0;
		for (Map.Entry<String, Integer> entry : side.entrySet()) {
			if (!(require(entry.getKey()) instanceof Isotope isotope)) {
				throw new IllegalStateException("Accelerator reaction " + reaction.id() + " needs isotopes, got " + entry.getKey());
			}
			total += isotope.massNumber() * entry.getValue();
		}
		return total;
	}

	private int atomicNumber(String symbol) {
		if (symbol.equals(NEUTRON_SYMBOL)) {
			return 0;
		}
		return elements.values().stream()
			.filter(element -> element.symbol().equals(symbol))
			.mapToInt(Element::atomicNumber)
			.findFirst()
			.orElseThrow(() -> new IllegalStateException("Unknown element " + symbol));
	}

	public void validate(Reaction reaction) {
		if (reaction.inputs().isEmpty() || reaction.outputs().isEmpty()) {
			throw new IllegalStateException("Reaction " + reaction.id() + " needs at least one input and one output");
		}
		if (reaction.inputs().values().stream().anyMatch(amount -> amount <= 0) || reaction.outputs().values().stream().anyMatch(amount -> amount <= 0)) {
			throw new IllegalStateException("Reaction " + reaction.id() + " has an amount below 1");
		}
		if (reaction.type() == ReactionType.ACCELERATOR || reaction.type() == ReactionType.FISSION) {
			int before = protons(reaction.inputs());
			int after = protons(reaction.outputs());
			if (before != after) {
				throw new IllegalStateException("Reaction " + reaction.id() + " does not conserve protons: " + before + " -> " + after);
			}
			int massBefore = nucleons(reaction, reaction.inputs());
			int massAfter = nucleons(reaction, reaction.outputs());
			if (massBefore != massAfter) {
				throw new IllegalStateException("Reaction " + reaction.id() + " does not conserve nucleons: " + massBefore + " -> " + massAfter);
			}
		} else if (reaction.type() == ReactionType.DECAY) {
			int massBefore = nucleons(reaction, reaction.inputs());
			int massAfter = nucleons(reaction, reaction.outputs());
			if (massBefore != massAfter) {
				throw new IllegalStateException("Decay " + reaction.id() + " does not conserve nucleons: " + massBefore + " -> " + massAfter);
			}
		} else {
			Map<String, Integer> left = countAtoms(reaction, reaction.inputs());
			Map<String, Integer> right = countAtoms(reaction, reaction.outputs());
			if (!left.equals(right)) {
				throw new IllegalStateException("Reaction " + reaction.id() + " is not balanced: " + left + " -> " + right);
			}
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

	private static Isotope parseIsotope(JsonObject json, Map<String, Element> elements) {
		if (!json.has("element")) {
			return new Isotope(
				json.get("id").getAsString(),
				json.get("name").getAsString(),
				json.get("symbol").getAsString(),
				json.get("z").getAsInt(),
				json.get("mass").getAsInt(),
				MatterState.parse(json.get("state").getAsString()),
				false,
				Integer.parseInt(json.get("color").getAsString(), 16),
				OptionalDouble.empty(),
				OptionalDouble.empty(),
				OptionalDouble.empty(),
				OptionalDouble.empty()
			);
		}
		Element element = elements.get(json.get("element").getAsString());
		if (element == null) {
			throw new IllegalStateException("Isotope of unknown element " + json.get("element").getAsString());
		}
		int mass = json.get("mass").getAsInt();
		return new Isotope(
			element.id() + "_" + mass,
			element.displayName() + "-" + mass,
			element.symbol(),
			element.atomicNumber(),
			mass,
			element.state(),
			element.metal(),
			element.color(),
			optionalDouble(json, "abundance"),
			optionalDouble(json, "half_life"),
			element.gasFormationEnthalpy(),
			element.boilingPoint()
		);
	}

	private static Compound parseCompound(JsonObject json, Map<String, Element> elements, Map<String, Isotope> isotopes, Map<String, Compound> earlier) {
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
			List<String> parts = new ArrayList<>();
			double total = 0;
			boolean known = true;
			for (Map.Entry<String, Integer> component : components.entrySet()) {
				Substance substance = elements.containsKey(component.getKey()) ? elements.get(component.getKey()) : isotopes.containsKey(component.getKey()) ? isotopes.get(component.getKey()) : earlier.get(component.getKey());
				if (substance == null) {
					throw new IllegalStateException("Mixture " + json.get("id").getAsString() + " uses unknown component " + component.getKey());
				}
				substance.atoms().forEach((symbol, count) -> atoms.merge(symbol, count * component.getValue(), Integer::sum));
				parts.add(component.getValue() == 1 ? substance.formula() : component.getValue() + " " + substance.formula());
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
			json.has("separation") ? Optional.of(Separation.parse(json.getAsJsonObject("separation"))) : Optional.empty(),
			json.has("item") ? Optional.of(json.get("item").getAsString()) : Optional.empty()
		);
	}

	private static Optional<OreSpec> parseOre(JsonObject json) {
		boolean present = json.has("ore") && !json.get("ore").isJsonNull();
		return present ? Optional.of(OreSpec.parse(json.getAsJsonObject("ore"))) : Optional.empty();
	}

	public static Reaction parseReaction(JsonObject json) {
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
			List<String> ids = new ArrayList<>();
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
