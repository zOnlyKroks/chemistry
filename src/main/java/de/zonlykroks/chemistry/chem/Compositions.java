package de.zonlykroks.chemistry.chem;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeSet;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;

// Formulas for item tooltips. Our items use their substance, the rest goes through vanilla_compositions.json.
// First rule whose regex matches the item path wins. "formula" is a formula or substance id (empty = no tooltip),
// "alias" looks up another item path instead, $1 etc. work.
public final class Compositions {
	private static final String BUILTIN_FILE = "/chemistry_data/vanilla_compositions.json";
	private static final int MAX_ALIAS_DEPTH = 8;
	private static final Pattern SUBSTANCE_ID = Pattern.compile("[a-z][a-z0-9_]*");
	private static final Pattern SUBSCRIPTABLE = Pattern.compile("(?<=[A-Za-z)\\]])\\d+");
	private static final String SUBSCRIPTS = "₀₁₂₃₄₅₆₇₈₉";

	public record Rule(String namespace, Pattern pattern, String formula, String alias) {
		boolean matchesNamespace(Identifier item) {
			return namespace.equals(item.getNamespace());
		}
	}

	private static final Map<Identifier, Optional<String>> CACHE = new ConcurrentHashMap<>();

	private static volatile List<Rule> builtin;
	private static volatile List<Rule> rules;

	private Compositions() {
	}

	public static Optional<String> of(Item item) {
		return CACHE.computeIfAbsent(BuiltInRegistries.ITEM.getKey(item), key -> {
			Optional<Rule> rule = find(key, key.getPath(), 0);
			if (rule.isPresent()) {
				return rule.filter(matched -> !matched.formula().isEmpty()).map(Rule::formula);
			}
			return substanceFormula(item);
		});
	}

	// Ca5(PO4)3OH -> Ca₅(PO₄)₃OH, leaves the 2 in "2 KNO3" alone
	public static String display(String formula) {
		return SUBSCRIPTABLE.matcher(formula).replaceAll(result -> {
			StringBuilder subscript = new StringBuilder();
			result.group().chars().forEach(digit -> subscript.append(SUBSCRIPTS.charAt(digit - '0')));
			return subscript.toString();
		});
	}

	// vanilla items without a rule, logged so we notice new ones after an update
	public static List<String> uncovered() {
		TreeSet<String> missing = new TreeSet<>();
		for (Identifier key : BuiltInRegistries.ITEM.keySet()) {
			if (!key.getNamespace().equals(Identifier.DEFAULT_NAMESPACE)) {
				continue;
			}
			if (find(key, key.getPath(), 0).isEmpty() && substanceFormula(BuiltInRegistries.ITEM.getValue(key)).isEmpty()) {
				missing.add(key.getPath());
			}
		}
		return List.copyOf(missing);
	}

	public static void setExtraRules(List<Rule> extra) {
		List<Rule> merged = new ArrayList<>(extra);
		merged.addAll(builtinRules());
		rules = List.copyOf(merged);
		CACHE.clear();
	}

	public static List<Rule> parse(JsonElement source) {
		List<Rule> parsed = new ArrayList<>();
		List<JsonElement> entries = source.isJsonArray()
			? source.getAsJsonArray().asList()
			: source.getAsJsonObject().getAsJsonArray("rules").asList();
		for (JsonElement entry : entries) {
			JsonObject json = entry.getAsJsonObject();
			String namespace = json.has("namespace") ? json.get("namespace").getAsString() : Identifier.DEFAULT_NAMESPACE;
			Pattern pattern = Pattern.compile(json.get("match").getAsString());
			if (json.has("alias")) {
				parsed.add(new Rule(namespace, pattern, null, json.get("alias").getAsString()));
				continue;
			}
			parsed.add(new Rule(namespace, pattern, resolveSubstance(json.get("formula").getAsString(), pattern), null));
		}
		return parsed;
	}

	private static String resolveSubstance(String formula, Pattern pattern) {
		if (!SUBSTANCE_ID.matcher(formula).matches()) {
			return formula;
		}
		Optional<Substance> substance = ChemistryData.get().substance(formula);
		if (substance.isEmpty()) {
			throw new IllegalStateException("Rule " + pattern + " names unknown substance " + formula);
		}
		return substance.get().formula();
	}

	private static Optional<String> substanceFormula(Item item) {
		return ChemistryRegistry.get().materials().substanceForDisplay(item)
			.flatMap(id -> ChemistryData.get().substance(id))
			.map(Substance::formula);
	}

	private static Optional<Rule> find(Identifier item, String path, int depth) {
		for (Rule rule : rules()) {
			if (!rule.matchesNamespace(item)) {
				continue;
			}
			Matcher matcher = rule.pattern().matcher(path);
			if (!matcher.matches()) {
				continue;
			}
			if (rule.alias() == null) {
				return Optional.of(rule);
			}
			if (depth >= MAX_ALIAS_DEPTH) {
				Chemistry.LOGGER.error("Composition rule {} loops on {}", rule.pattern(), item);
				return Optional.empty();
			}
			return find(item, substitute(rule.alias(), matcher), depth + 1);
		}
		return Optional.empty();
	}

	private static String substitute(String alias, Matcher matcher) {
		String result = alias;
		for (int group = matcher.groupCount(); group >= 1; group--) {
			result = result.replace("$" + group, matcher.group(group) == null ? "" : matcher.group(group));
		}
		return result;
	}

	private static List<Rule> rules() {
		List<Rule> loaded = rules;
		if (loaded == null) {
			loaded = builtinRules();
			rules = loaded;
		}
		return loaded;
	}

	private static synchronized List<Rule> builtinRules() {
		if (builtin == null) {
			builtin = readBuiltin();
		}
		return builtin;
	}

	private static List<Rule> readBuiltin() {
		try (InputStream stream = Compositions.class.getResourceAsStream(BUILTIN_FILE)) {
			if (stream == null) {
				throw new IllegalStateException("Missing resource " + BUILTIN_FILE);
			}
			try (Reader reader = new InputStreamReader(stream, StandardCharsets.UTF_8)) {
				return List.copyOf(parse(JsonParser.parseReader(reader)));
			}
		} catch (IOException | RuntimeException e) {
			Chemistry.LOGGER.error("Could not load {}: {}", BUILTIN_FILE, e.getMessage());
			return List.of();
		}
	}
}
