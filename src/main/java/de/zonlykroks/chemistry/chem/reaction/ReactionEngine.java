package de.zonlykroks.chemistry.chem.reaction;

import de.zonlykroks.chemistry.fluid.FluidSet;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidConstants;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.fabricmc.fabric.api.transfer.v1.transaction.TransactionContext;

public final class ReactionEngine {
	public record Ports(Storage<ItemVariant> items, Storage<FluidVariant> fluids) {
	}

	private ReactionEngine() {
	}

	public static boolean canRun(Reaction reaction, ReactionType type, int temperatureKelvin, int pressureBar) {
		return reaction.type() == type
			&& temperatureKelvin >= reaction.temperatureKelvin()
			&& temperatureKelvin <= reaction.maxTemperatureKelvin()
			&& pressureBar >= reaction.minPressureBar();
	}

	// Reactants are drawn only from the input ports and products are placed only into the output ports.
	public static boolean tryRun(Reaction reaction, Ports inputs, Ports outputs) {
		try (Transaction transaction = Transaction.openOuter()) {
			for (String catalyst : reaction.catalysts()) {
				if (!hasCatalyst(catalyst, inputs, transaction)) {
					return false;
				}
			}
			for (var input : reaction.inputs().entrySet()) {
				if (!transfer(input.getKey(), input.getValue(), false, inputs, transaction)) {
					return false;
				}
			}
			for (var output : reaction.outputs().entrySet()) {
				if (!transfer(output.getKey(), output.getValue(), true, outputs, transaction)) {
					return false;
				}
			}
			transaction.commit();
			return true;
		}
	}

	private static boolean hasCatalyst(String id, Ports inputs, TransactionContext outer) {
		try (Transaction probe = outer.openNested()) {
			return transfer(id, 1, false, inputs, probe);
		}
	}

	private static boolean transfer(String id, int units, boolean insert, Ports ports, TransactionContext transaction) {
		ChemistryRegistry registry = ChemistryRegistry.get();
		FluidSet fluid = registry.materials().fluids().get(id);
		if (fluid != null) {
			FluidVariant variant = FluidVariant.of(fluid.fluid());
			long amount = units * FluidConstants.BUCKET;
			long moved = insert ? ports.fluids().insert(variant, amount, transaction) : ports.fluids().extract(variant, amount, transaction);
			return moved == amount;
		}
		ItemVariant variant = ItemVariant.of(registry.materials().itemFor(id).orElseThrow());
		long moved = insert ? ports.items().insert(variant, units, transaction) : ports.items().extract(variant, units, transaction);
		return moved == units;
	}
}
