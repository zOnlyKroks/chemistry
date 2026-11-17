package de.zonlykroks.chemistry.block.machine;

import de.zonlykroks.chemistry.block.power.Fuels;
import de.zonlykroks.chemistry.chem.ChemistryData;
import de.zonlykroks.chemistry.chem.Reaction;
import de.zonlykroks.chemistry.chem.ReactionType;
import de.zonlykroks.chemistry.menu.machine.ReactorMenu;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.state.BlockState;

public class ElectrolyzerBlockEntity extends ReactorBlockEntity {
	private static final double CELL_EFFICIENCY = 0.7;
	private static final long MINIMUM_COST = 400;

	public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().electrolyzer().type(), pos, state);
		energy(200_000, 10_000, 0);
	}

	@Override
	protected MenuType<ReactorMenu> menuType() {
		return ChemistryRegistry.get().electrolyzer().menu();
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ELECTROLYSIS;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return energyCost(reaction, thermal().kelvin());
	}

	// The cell has to supply at least the reaction enthalpy, divided by the cell efficiency.
	public static long energyCost(Reaction reaction, double kelvin) {
		return ChemistryData.get().reactionEnthalpy(reaction, kelvin)
			.stream()
			.mapToLong(enthalpy -> Math.max(MINIMUM_COST, Math.round(Math.max(0, enthalpy) * Fuels.ENERGY_PER_KILOJOULE / CELL_EFFICIENCY)))
			.findFirst()
			.orElse(MINIMUM_COST);
	}
}
