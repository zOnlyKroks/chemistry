package de.zonlykroks.chemistry.recipe;

import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;
import de.zonlykroks.chemistry.registry.MaterialRegistry;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class PressingRecipes {
	public record Entry(String name, Item input, Item output, int count) implements ProcessingRecipe {
	}

	private static List<Entry> cache;

	private PressingRecipes() {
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
		MaterialRegistry materials = ChemistryRegistry.get().materials();
		List<Entry> entries = new ArrayList<>();
		materials.items(MaterialForm.INGOT).forEach((id, ingot) -> {
			Item plate = materials.items(MaterialForm.PLATE).get(id);
			if (plate != null) {
				entries.add(new Entry("plate_" + id, ingot, plate, 1));
			}
		});
		return List.copyOf(entries);
	}
}
