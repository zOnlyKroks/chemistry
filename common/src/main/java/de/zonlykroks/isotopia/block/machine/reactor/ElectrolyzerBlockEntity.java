package de.zonlykroks.isotopia.block.machine.reactor;

import de.zonlykroks.isotopia.block.power.Fuels;
import de.zonlykroks.isotopia.chem.IsotopiaData;
import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ElectrolyzerBlockEntity extends ReactorBlockEntity {

	public ElectrolyzerBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().electrolyzer().type(), pos, state);
		energy(200_000, 10_000, 0);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ELECTROLYSIS;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return energyCost(reaction, thermal().kelvin());
	}

	// reaction enthalpy / cell efficiency
	public static long energyCost(Reaction reaction, double kelvin) {
		return IsotopiaData.get().reactionEnthalpy(reaction, kelvin)
			.stream()
			.mapToLong(enthalpy -> Math.max(IsotopiaConfig.get().machines.electrolyzerMinimumEnergy, Math.round(Math.max(0, enthalpy) * Fuels.ENERGY_PER_KILOJOULE / IsotopiaConfig.get().machines.electrolyzerEfficiency)))
			.findFirst()
			.orElse(IsotopiaConfig.get().machines.electrolyzerMinimumEnergy);
	}
}
