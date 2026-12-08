package de.zonlykroks.chemistry.multiblock;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.chem.reaction.Reactions;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class FissionFuels {
	public static final String NEUTRON = "neutron";

	private static Map<Item, Reaction> fuels;

	static {
		Reactions.onChange(FissionFuels::invalidate);
	}

	private FissionFuels() {
	}

	private static synchronized void invalidate() {
		fuels = null;
	}

	private static synchronized Map<Item, Reaction> fuels() {
		if (fuels == null) {
			Map<Item, Reaction> built = new LinkedHashMap<>();
			for (Reaction reaction : Reactions.all()) {
				if (reaction.type() == ReactionType.FISSION) {
					fuelItem(reaction).ifPresent(item -> built.put(item, reaction));
				}
			}
			fuels = built;
		}
		return fuels;
	}

	private static Optional<Item> fuelItem(Reaction reaction) {
		return reaction.inputs().keySet().stream()
			.filter(id -> !id.equals(NEUTRON))
			.findFirst()
			.flatMap(id -> ChemistryRegistry.get().materials().itemFor(id));
	}

	private static List<Item> fragmentItems(Reaction reaction) {
		return reaction.outputs().keySet().stream()
			.filter(id -> !id.equals(NEUTRON))
			.map(id -> ChemistryRegistry.get().materials().itemFor(id).orElseThrow())
			.toList();
	}

	public static Optional<Reaction> next(SimpleContainer items, int fuelSlots) {
		Map<Item, Reaction> table = fuels();
		for (int slot = 0; slot < fuelSlots; slot++) {
			ItemStack stack = items.getItem(slot);
			if (!stack.isEmpty() && table.containsKey(stack.getItem())) {
				return Optional.of(table.get(stack.getItem()));
			}
		}
		return Optional.empty();
	}

	public static boolean hasRoomForFragments(SimpleContainer items, int firstOutputSlot, Reaction reaction) {
		for (Item fragment : fragmentItems(reaction)) {
			boolean room = false;
			for (int slot = firstOutputSlot; slot < items.getContainerSize(); slot++) {
				ItemStack stack = items.getItem(slot);
				if (stack.isEmpty() || (stack.is(fragment) && stack.getCount() < stack.getMaxStackSize())) {
					room = true;
					break;
				}
			}
			if (!room) {
				return false;
			}
		}
		return true;
	}

	public static void consume(SimpleContainer items, int fuelSlots, Reaction reaction) {
		Item fuel = fuelItem(reaction).orElseThrow();
		for (int slot = 0; slot < fuelSlots; slot++) {
			ItemStack stack = items.getItem(slot);
			if (stack.is(fuel)) {
				stack.shrink(1);
				items.setChanged();
				return;
			}
		}
	}

	public static void depositFragments(SimpleContainer items, int firstOutputSlot, Reaction reaction) {
		for (Item fragment : fragmentItems(reaction)) {
			for (int slot = firstOutputSlot; slot < items.getContainerSize(); slot++) {
				ItemStack stack = items.getItem(slot);
				if (stack.isEmpty()) {
					items.setItem(slot, new ItemStack(fragment));
					break;
				}
				if (stack.is(fragment) && stack.getCount() < stack.getMaxStackSize()) {
					stack.grow(1);
					break;
				}
			}
		}
		items.setChanged();
	}
}
