package de.zonlykroks.isotopia.block.machine.reactor;

import de.zonlykroks.isotopia.chem.reaction.Reaction;
import de.zonlykroks.isotopia.chem.reaction.ReactionType;
import de.zonlykroks.isotopia.config.IsotopiaConfig;
import de.zonlykroks.isotopia.registry.IsotopiaRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class OreSeparatorBlockEntity extends ReactorBlockEntity {
	private static final int RUNS_PER_CYCLE = 4;

	public OreSeparatorBlockEntity(BlockPos pos, BlockState state) {
		super(IsotopiaRegistry.get().machines().oreSeparator().type(), pos, state);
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
		return IsotopiaConfig.get().machines.oreSeparatorEnergy;
	}
}
