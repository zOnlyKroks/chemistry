package de.zonlykroks.chemistry.recipe;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class CrushingRecipes {
	public record Entry(String name, Item input, Item output, int count) implements ProcessingRecipe {
	}

	private record VanillaSource(String name, Item input, String substance, int count) {
	}

	private static final int ORE_YIELD = 2;
	private static final List<VanillaSource> VANILLA = List.of(
		new VanillaSource("raw_iron", Items.RAW_IRON, "magnetite", 1),
		new VanillaSource("raw_copper", Items.RAW_COPPER, "chalcopyrite", 1),
		new VanillaSource("raw_gold", Items.RAW_GOLD, "gold", 1),
		new VanillaSource("coal", Items.COAL, "carbon", 2),
		new VanillaSource("charcoal", Items.CHARCOAL, "carbon", 2),
		new VanillaSource("sand", Items.SAND, "silicon_dioxide", 2),
		new VanillaSource("red_sand", Items.RED_SAND, "silicon_dioxide", 2),
		new VanillaSource("quartz", Items.QUARTZ, "silicon_dioxide", 2),
		new VanillaSource("calcite", Items.CALCITE, "calcium_carbonate", 2),
		new VanillaSource("bone_meal", Items.BONE_MEAL, "apatite", 1),
		new VanillaSource("gunpowder", Items.GUNPOWDER, "potassium_nitrate", 1),
		new VanillaSource("sugar", Items.SUGAR, "sucrose", 1),
		// both HgS
		new VanillaSource("redstone", Items.REDSTONE, "cinnabar", 1),
		new VanillaSource("pumpkin_seeds", Items.PUMPKIN_SEEDS, "beta_sitosterol", 1)
	);

	private static List<Entry> cache;

	private CrushingRecipes() {
	}

	public static synchronized List<Entry> all() {
		if (cache == null) {
			cache = build();
		}
		return cache;
	}

	public static Optional<Entry> find(ItemStack stack) {
		return all().stream().filter(entry -> stack.is(entry.input())).findFirst();
	}

	private static List<Entry> build() {
		ChemistryRegistry registry = ChemistryRegistry.get();
		List<Entry> entries = new ArrayList<>();
		registry.materials().items(MaterialForm.ORE).forEach((id, ore) -> {
			Item dust = registry.materials().items(MaterialForm.DUST).get(id);
			if (dust != null) {
				entries.add(new Entry("ore_" + id, ore, dust, ORE_YIELD));
			}
		});
		registry.materials().items(MaterialForm.INGOT).forEach((id, ingot) -> {
			Item dust = registry.materials().items(MaterialForm.DUST).get(id);
			if (dust != null) {
				entries.add(new Entry("ingot_" + id, ingot, dust, 1));
			}
		});
		// 1 ingot = 1 plate = 1 dust
		registry.materials().items(MaterialForm.PLATE).forEach((id, plate) -> {
			Item dust = registry.materials().items(MaterialForm.DUST).get(id);
			if (dust != null) {
				entries.add(new Entry("plate_" + id, plate, dust, 1));
			}
		});
		VANILLA.forEach(source -> entries.add(new Entry(source.name(), source.input(), registry.materials().items(MaterialForm.DUST).get(source.substance()), source.count())));
		entries.add(new Entry("ice", Items.ICE, Items.SNOWBALL, 4));
		return List.copyOf(entries);
	}
}
