package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class OreSeparatorBlockEntity extends ReactorBlockEntity {
	private static final int RUNS_PER_CYCLE = 4;

	public OreSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().oreSeparator().type(), pos, state);
		energy(40_000, 2_000, 0);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.ORE_SEPARATION;
	}

	@Override
	protected int runsPerCycle() {
		return RUNS_PER_CYCLE;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return ChemistryConfig.get().machines.oreSeparatorEnergy;
	}
}
