package de.zonlykroks.chemistry.radiation;

import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Element;
import de.zonlykroks.chemistry.chem.Isotope;
import de.zonlykroks.chemistry.chem.Substance;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;
import de.zonlykroks.chemistry.registry.MaterialForm;

import java.util.Comparator;

import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class Radiation {
	public static final double MILD = 1.0;
	public static final double SEVERE = 3.0;
	public static final double LETHAL = 6.0;

	private static final double AVOGADRO_LN2 = 6.02214076e23 * Math.log(2);
	private static final double HARMLESS_LOG_BQ_PER_GRAM = 9.0;
	private static final double DECADES_PER_UNIT = 5.0;
	private static final double MAX_ACTIVITY = 2.0;
	private static final double SHIELD_PER_LEAD_PLATE = 0.1;
	private static final double MAX_SHIELDING = 0.9;

	private Radiation() {
	}

	public static double specificActivity(int massNumber, double halfLifeSeconds) {
		return AVOGADRO_LN2 / (massNumber * halfLifeSeconds);
	}

	public static double activityScore(int massNumber, double halfLifeSeconds) {
		double decades = Math.log10(specificActivity(massNumber, halfLifeSeconds));
		return Math.clamp((decades - HARMLESS_LOG_BQ_PER_GRAM) / DECADES_PER_UNIT, 0, MAX_ACTIVITY);
	}

	public static double activityPerItem(ItemStack stack) {
		if (stack.isEmpty()) {
			return 0;
		}
		return ChemistryRegistry.get().materials().substanceOfItem(stack.getItem())
			.flatMap(id -> ChemistryData.get().substance(id))
			.map(Radiation::activity)
			.orElse(0.0);
	}

	private static double activity(Substance substance) {
		if (substance instanceof Isotope isotope) {
			return isotope.halfLifeSeconds().stream()
				.map(seconds -> activityScore(isotope.massNumber(), seconds))
				.findFirst()
				.orElse(0.0);
		}
		if (substance instanceof Element element && element.radioactive()) {
			return ChemistryData.get().isotopes().stream()
				.filter(isotope -> isotope.symbol().equals(element.symbol()) && isotope.halfLifeSeconds().isPresent())
				.max(Comparator.comparingDouble(isotope -> isotope.halfLifeSeconds().getAsDouble()))
				.map(isotope -> activityScore(isotope.massNumber(), isotope.halfLifeSeconds().getAsDouble()))
				.orElse(0.0);
		}
		return 0;
	}

	public static double rawDose(Player player) {
		Inventory inventory = player.getInventory();
		double dose = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			double activity = activityPerItem(stack);
			if (activity > 0) {
				dose += activity * Math.sqrt(stack.getCount()) / 2;
			}
		}
		return dose;
	}

	public static double shielding(Player player) {
		Item leadPlate = ChemistryRegistry.get().materials().items(MaterialForm.PLATE).get("lead");
		Inventory inventory = player.getInventory();
		int plates = 0;
		for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.is(leadPlate)) {
				plates += stack.getCount();
			}
		}
		return Math.min(MAX_SHIELDING, plates * SHIELD_PER_LEAD_PLATE);
	}

	public static double effectiveDose(Player player) {
		return rawDose(player) * (1 - shielding(player));
	}
}
