package de.zonlykroks.chemistry.block.machine.reactor;

import de.zonlykroks.chemistry.chem.reaction.Reaction;
import de.zonlykroks.chemistry.chem.reaction.ReactionType;
import de.zonlykroks.chemistry.config.ChemistryConfig;
import de.zonlykroks.chemistry.registry.ChemistryRegistry;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class DistillationColumnBlockEntity extends ReactorBlockEntity {
	private static final int RUNS_PER_CYCLE = 2;

	public DistillationColumnBlockEntity(BlockPos pos, BlockState state) {
		super(ChemistryRegistry.get().machines().distillationColumn().type(), pos, state);
		energy(60_000, 3_000, 0);
	}

	@Override
	protected ReactionType reactionType() {
		return ReactionType.DISTILLATION;
	}

	@Override
	protected int runsPerCycle() {
		return RUNS_PER_CYCLE;
	}

	@Override
	protected long energyCost(Reaction reaction) {
		return ChemistryConfig.get().machines.distillationEnergy;
	}
}
