package de.zonlykroks.chemistry.guide;

import de.zonlykroks.chemistry.Chemistry;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.klikli_dev.modonomicon.book.Book;
import com.klikli_dev.modonomicon.book.BookCategory;
import com.klikli_dev.modonomicon.book.entries.BookEntry;
import com.klikli_dev.modonomicon.data.BookDataManager;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.event.Event;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;

// Generates the recipe chapter from the loaded reactions.
// Modonomicon drops its books on reload and rebuilds them on the first sync, so this has to run right before that.
public final class GuideRecipes {
	private static final Identifier BOOK = Chemistry.id("guide");
	private static final Identifier CATEGORY = Chemistry.id("recipes");
	private static final Identifier PHASE = Chemistry.id("guide_recipes");
	private static final int REACTIONS_PER_PAGE = 2;

	private GuideRecipes() {
	}

	public static void register() {
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.addPhaseOrdering(PHASE, Event.DEFAULT_PHASE);
		ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(PHASE, (player, joined) -> {
			Book book = BookDataManager.get().getBook(BOOK);
			if (book != null && book.getCategory(CATEGORY) == null) {
				fill(book, player.level().registryAccess());
			}
		});
	}

	private static void fill(Book book, HolderLookup.Provider registries) {
		BookCategory category = BookCategory.fromJson(CATEGORY, category(), registries);
		book.addCategory(category);

		Map<String, List<Reaction>> byProduct = new TreeMap<>(Comparator.comparing((String id) -> name(id).toLowerCase(Locale.ROOT))
			.thenComparing(Comparator.naturalOrder()));
		Reactions.all().stream().sorted(Comparator.comparing(Reaction::id)).forEach(reaction -> reaction.outputs().keySet()
			.stream()
			.filter(id -> !id.equals("neutron"))
			.forEach(id -> byProduct.computeIfAbsent(id, unused -> new ArrayList<>()).add(reaction)));

		int index = 0;
		for (Map.Entry<String, List<Reaction>> product : byProduct.entrySet()) {
			category.addEntry(BookEntry.fromJson(entry(product.getKey(), product.getValue(), index++), registries));
		}
	}

	private static JsonObject category() {
		JsonObject json = new JsonObject();
		json.addProperty("name", "Recipes");
		json.addProperty("display_mode", "index");
		json.addProperty("sort_number", 100);
		json.add("icon", icon(ChemistryRegistry.get().machines().reactor().block().asItem()));
		return json;
	}

	private static JsonObject entry(String product, List<Reaction> reactions, int index) {
		JsonObject json = new JsonObject();
		json.addProperty("type", "modonomicon:content");
		json.addProperty("id", Chemistry.MOD_ID + ":recipes/" + product.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
		json.addProperty("category", CATEGORY.toString());
		json.addProperty("name", name(product));
		json.addProperty("x", 0);
		json.addProperty("y", index);
		json.addProperty("sort_number", index);
		json.add("icon", icon(ChemistryRegistry.get().materials().itemFor(product).orElse(Items.BOOK)));

		JsonArray pages = new JsonArray();
		for (int start = 0; start < reactions.size(); start += REACTIONS_PER_PAGE) {
			List<Reaction> shown = reactions.subList(start, Math.min(start + REACTIONS_PER_PAGE, reactions.size()));
			// component instead of a string, otherwise it gets parsed as markdown
			JsonObject text = new JsonObject();
			text.addProperty("text", String.join("\n\n", shown.stream().map(GuideRecipes::describe).toList()));

			JsonObject page = new JsonObject();
			page.addProperty("type", "modonomicon:text");
			page.addProperty("id", "page_" + pages.size());
			page.addProperty("title", start == 0 ? name(product) : "");
			page.add("text", text);
			pages.add(page);
		}
		json.add("pages", pages);
		return json;
	}

	private static String describe(Reaction reaction) {
		StringBuilder text = new StringBuilder(machine(reaction)).append('\n')
			.append(side(reaction.inputs())).append(" → ").append(side(reaction.outputs()));
		if (reaction.temperatureKelvin() > 0) {
			text.append('\n').append(reaction.maxTemperatureKelvin() == Integer.MAX_VALUE
				? "at least " + reaction.temperatureKelvin() + " K"
				: reaction.temperatureKelvin() + " to " + reaction.maxTemperatureKelvin() + " K");
		}
		if (reaction.minPressureBar() > 1) {
			text.append("\nat least ").append(reaction.minPressureBar()).append(" bar");
		}
		if (!reaction.catalysts().isEmpty()) {
			text.append("\ncatalyst: ").append(String.join(", ", reaction.catalysts().stream().map(GuideRecipes::name).toList()));
		}
		return text.toString();
	}

	private static String machine(Reaction reaction) {
		return switch (reaction.type()) {
			case THERMAL -> reaction.minPressureBar() > 1 ? "Pressure Reactor" : "Chemical Reactor";
			case ELECTROLYSIS -> "Electrolyzer";
			case ORE_SEPARATION -> "Ore Separator";
			case DISTILLATION -> "Distillation Column";
			case ACCELERATOR -> "Particle Accelerator";
			case ISOTOPE_SEPARATION -> "Isotope Separator";
			case DECAY -> "Decay Chamber";
			case FISSION -> "Nuclear Reactor";
		};
	}

	private static String side(Map<String, Integer> side) {
		return String.join(" + ", side.entrySet().stream().sorted(Map.Entry.comparingByKey()).map(part -> {
			String formula = ChemistryData.get().substance(part.getKey()).map(Substance::formula).orElse(part.getKey());
			return part.getValue() == 1 ? formula : part.getValue() + " " + formula;
		}).toList());
	}

	private static String name(String id) {
		return ChemistryData.get().substance(id).map(Substance::displayName).orElse(id);
	}

	private static JsonObject icon(Item item) {
		JsonObject json = new JsonObject();
		json.addProperty("id", BuiltInRegistries.ITEM.getKey(item).toString());
		return json;
	}
}
