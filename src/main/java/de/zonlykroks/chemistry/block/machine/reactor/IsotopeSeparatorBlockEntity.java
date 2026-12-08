package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class IsotopeSeparatorBlockEntity extends ReactorBlockEntity {

	public IsotopeSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().isotopeSeparator().type(), pos, state);
		energy(200_000, 10_000, 0);
	}

	public static long costFor(Reaction reaction) {
		return ChemistryConfig.get().machines.isotopeSeparatorEnergy + ChemistryConfig.get().machines.isotopeSeparatorEnergyPerInput * reaction.inputs().values().stream().mapToInt(Integer::intValue).sum();
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ISOTOPE_SEPARATION;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return costFor(reaction);
	}
}
